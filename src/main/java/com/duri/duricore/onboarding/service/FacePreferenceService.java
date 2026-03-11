package com.duri.duricore.onboarding.service;

import com.duri.duricore.entity.Profile;
import com.duri.duricore.onboarding.dto.AnswerDto;
import com.duri.duricore.onboarding.exception.OnboardingException;
import com.duri.duricore.onboarding.exception.OnboardingErrorCode;
import com.duri.duricore.onboarding.model.Choice;
import com.duri.duricore.onboarding.model.Question;
import com.duri.duricore.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 얼굴 취향 이지선다 답변 처리 서비스
 * 
 * 정책:
 * - 중복 제출: 거부 (CONFLICT 에러 반환)
 * - profile이 없으면 예외 발생 (회원가입 단계 오류)
 * - face_preference가 이미 존재하면 중복 제출로 간주
 * - 타임아웃된 답변은 무시
 * - 답변을 배열로 저장: [0,0,0,0,0,1,1,1,1,1]
 *   - 각 인덱스는 질문 순서 (q1~q10)
 *   - 값은 선택지 (0: 첫 번째 선택지, 1: 두 번째 선택지)
 */
@Service
@RequiredArgsConstructor
public class FacePreferenceService {

    private final ProfileRepository profileRepository;
    private final QuestionLoaderService questionLoaderService;

    /**
     * 답변 제출 및 face_preference 배열로 저장
     * 
     * @param userId 사용자 ID
     * @param answers 답변 목록 (questionId, choiceId, isTimeout 포함)
     */
    @Transactional
    public void submitAnswers(Long userId, List<AnswerDto> answers) {
        Profile profile = profileRepository.findByUserUserId(userId)
                .orElseThrow(() -> new OnboardingException(OnboardingErrorCode.PROFILE_NOT_FOUND));

        // 중복 제출 체크: face_preference가 이미 존재하고 비어있지 않으면 중복 제출로 간주
        if (profile.getFacePreference() != null && !profile.getFacePreference().isEmpty()) {
            throw new OnboardingException(OnboardingErrorCode.DUPLICATE_SUBMISSION);
        }

        // 사용자의 성별 확인
        // Profile.gender: true = 남성(MALE), false = 여성(FEMALE)
        Boolean userGender = profile.getGender();
        String gender = Boolean.TRUE.equals(userGender) ? "MALE" : "FEMALE";

        // 해당 성별의 질문 목록 가져오기 (q1~q10 순서로 정렬됨)
        List<Question> questions = questionLoaderService.getQuestionsByGender(gender);

        // 답변을 질문 순서대로 정렬
        List<AnswerDto> sortedAnswers = answers.stream()
                .filter(a -> !Boolean.TRUE.equals(a.getIsTimeout())) // 타임아웃 제외
                .sorted(Comparator.comparing(AnswerDto::getQuestionId))
                .collect(Collectors.toList());

        // 질문 순서대로 배열 생성
        List<Integer> facePreferenceArray = new ArrayList<>();
        
        for (Question question : questions) {
            String questionId = question.getQuestionId();
            
            // 해당 질문에 대한 답변 찾기
            AnswerDto answer = sortedAnswers.stream()
                    .filter(a -> a.getQuestionId().equals(questionId))
                    .findFirst()
                    .orElse(null);

            if (answer == null) {
                // 답변이 없으면 타임아웃으로 간주하고 기본값 0 설정 (또는 예외 발생)
                throw new OnboardingException(OnboardingErrorCode.INVALID_QUESTION_ID);
            }

            // 선택지 검증
            Choice choice;
            try {
                choice = questionLoaderService.getChoiceById(gender, questionId, answer.getChoiceId());
            } catch (RuntimeException e) {
                throw new OnboardingException(OnboardingErrorCode.INVALID_CHOICE_ID);
            }

            // 선택지의 인덱스 찾기 (0: 첫 번째, 1: 두 번째)
            int choiceIndex = question.getChoices().indexOf(choice);
            if (choiceIndex == -1) {
                throw new OnboardingException(OnboardingErrorCode.INVALID_CHOICE_ID);
            }

            facePreferenceArray.add(choiceIndex);
        }

        // Profile 업데이트
        profile.setFacePreference(facePreferenceArray);
        profileRepository.save(profile);
    }

    /**
     * 현재 사용자의 face_preference 조회
     * 
     * @param userId 사용자 ID
     * @return face_preference 배열
     */
    @Transactional(readOnly = true)
    public List<Integer> getFacePreferenceResult(Long userId) {
        Profile profile = profileRepository.findByUserUserId(userId)
                .orElseThrow(() -> new OnboardingException(OnboardingErrorCode.PROFILE_NOT_FOUND));

        return profile.getFacePreference() != null ? profile.getFacePreference() : new ArrayList<>();
    }
}
