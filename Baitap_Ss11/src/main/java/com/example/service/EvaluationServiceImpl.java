package com.example.service;

import com.example.dto.CandidateScoreSummaryDTO;
import com.example.dto.EvaluationRequestDTO;
import com.example.dto.EvaluationResponseDTO;
import com.example.entity.Candidate;
import com.example.entity.CandidateStatus;
import com.example.entity.ContestRound;
import com.example.entity.Evaluation;
import com.example.exception.BadRequestException;
import com.example.exception.ResourceNotFoundException;
import com.example.repository.CandidateRepository;
import com.example.repository.ContestRoundRepository;
import com.example.repository.EvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final CandidateRepository candidateRepository;
    private final ContestRoundRepository contestRoundRepository;

    @Override
    @Transactional
    public EvaluationResponseDTO submitEvaluation(EvaluationRequestDTO requestDTO) {
        Candidate candidate = candidateRepository.findById(requestDTO.getCandidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + requestDTO.getCandidateId()));

        // Kiểm tra nghiệp vụ: Chỉ chấm điểm cho thí sinh đã được duyệt hồ sơ (APPROVED)
        if (candidate.getStatus() != CandidateStatus.APPROVED) {
            throw new BadRequestException("Không thể chấm điểm cho thí sinh chưa được duyệt hồ sơ. Trạng thái hiện tại: " + candidate.getStatus());
        }

        ContestRound round = contestRoundRepository.findById(requestDTO.getContestRoundId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vòng thi có ID: " + requestDTO.getContestRoundId()));

        // Kiểm tra trùng lặp: Một giám khảo chỉ được chấm điểm một lần cho một thí sinh trong một vòng thi
        if (evaluationRepository.existsByCandidateIdAndContestRoundIdAndJudgeName(
                requestDTO.getCandidateId(), requestDTO.getContestRoundId(), requestDTO.getJudgeName())) {
            throw new BadRequestException("Giám khảo '" + requestDTO.getJudgeName() 
                    + "' đã chấm điểm cho thí sinh này ở vòng thi '" + round.getName() + "'");
        }

        Evaluation evaluation = Evaluation.builder()
                .candidate(candidate)
                .contestRound(round)
                .score(requestDTO.getScore())
                .comments(requestDTO.getComments())
                .judgeName(requestDTO.getJudgeName())
                .build();

        return convertToResponseDTO(evaluationRepository.save(evaluation));
    }

    @Override
    @Transactional
    public EvaluationResponseDTO updateEvaluation(Long id, EvaluationRequestDTO requestDTO) {
        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu điểm có ID: " + id));

        // Kiểm tra trùng lặp nếu thay đổi giám khảo hoặc thí sinh hoặc vòng thi
        boolean isChange = !evaluation.getCandidate().getId().equals(requestDTO.getCandidateId())
                || !evaluation.getContestRound().getId().equals(requestDTO.getContestRoundId())
                || !evaluation.getJudgeName().equalsIgnoreCase(requestDTO.getJudgeName());

        if (isChange && evaluationRepository.existsByCandidateIdAndContestRoundIdAndJudgeName(
                requestDTO.getCandidateId(), requestDTO.getContestRoundId(), requestDTO.getJudgeName())) {
            throw new BadRequestException("Bản ghi điểm của giám khảo '" + requestDTO.getJudgeName() 
                    + "' dành cho thí sinh này ở vòng thi này đã tồn tại.");
        }

        Candidate candidate = candidateRepository.findById(requestDTO.getCandidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + requestDTO.getCandidateId()));
        
        if (candidate.getStatus() != CandidateStatus.APPROVED) {
            throw new BadRequestException("Thí sinh được chấm điểm phải ở trạng thái APPROVED.");
        }

        ContestRound round = contestRoundRepository.findById(requestDTO.getContestRoundId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vòng thi có ID: " + requestDTO.getContestRoundId()));

        evaluation.setCandidate(candidate);
        evaluation.setContestRound(round);
        evaluation.setScore(requestDTO.getScore());
        evaluation.setComments(requestDTO.getComments());
        evaluation.setJudgeName(requestDTO.getJudgeName());

        return convertToResponseDTO(evaluationRepository.save(evaluation));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluationResponseDTO> getAllEvaluations(Long candidateId, Long roundId) {
        List<Evaluation> list;
        if (candidateId != null && roundId != null) {
            list = evaluationRepository.findByCandidateIdAndContestRoundId(candidateId, roundId);
        } else if (candidateId != null) {
            list = evaluationRepository.findByCandidateId(candidateId);
        } else if (roundId != null) {
            list = evaluationRepository.findByContestRoundId(roundId);
        } else {
            list = evaluationRepository.findAll();
        }

        return list.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EvaluationResponseDTO getEvaluationById(Long id) {
        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu điểm có ID: " + id));
        return convertToResponseDTO(evaluation);
    }

    @Override
    @Transactional
    public void deleteEvaluation(Long id) {
        if (!evaluationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy phiếu điểm có ID: " + id);
        }
        evaluationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateScoreSummaryDTO getCandidateScoreSummary(Long candidateId) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ thí sinh có ID: " + candidateId));

        List<Evaluation> evaluations = evaluationRepository.findByCandidateId(candidateId);
        List<ContestRound> allRounds = contestRoundRepository.findAll();

        Map<Long, List<Evaluation>> evalsByRound = evaluations.stream()
                .collect(Collectors.groupingBy(e -> e.getContestRound().getId()));

        List<CandidateScoreSummaryDTO.RoundScoreDTO> roundScores = new ArrayList<>();
        double totalWeightedScore = 0.0;
        int totalWeight = 0;

        for (ContestRound round : allRounds) {
            List<Evaluation> roundEvals = evalsByRound.getOrDefault(round.getId(), List.of());
            Double avgScore = null;
            if (!roundEvals.isEmpty()) {
                double sum = roundEvals.stream().mapToDouble(Evaluation::getScore).sum();
                avgScore = sum / roundEvals.size();
                avgScore = BigDecimal.valueOf(avgScore).setScale(2, RoundingMode.HALF_UP).doubleValue();
                
                totalWeightedScore += avgScore * round.getWeight();
                totalWeight += round.getWeight();
            }

            roundScores.add(CandidateScoreSummaryDTO.RoundScoreDTO.builder()
                    .roundId(round.getId())
                    .roundName(round.getName())
                    .weight(round.getWeight())
                    .averageScore(avgScore)
                    .build());
        }

        Double finalScore = null;
        if (totalWeight > 0) {
            double rawFinalScore = totalWeightedScore / totalWeight;
            finalScore = BigDecimal.valueOf(rawFinalScore).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }

        return CandidateScoreSummaryDTO.builder()
                .candidateId(candidate.getId())
                .candidateName(candidate.getFullName())
                .universityName(candidate.getUniversity().getName())
                .roundScores(roundScores)
                .finalScore(finalScore)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateScoreSummaryDTO> getLeaderboard() {
        List<Candidate> approvedCandidates = candidateRepository.findAll().stream()
                .filter(c -> c.getStatus() == CandidateStatus.APPROVED)
                .collect(Collectors.toList());

        List<CandidateScoreSummaryDTO> leaderboard = new ArrayList<>();
        for (Candidate candidate : approvedCandidates) {
            leaderboard.add(getCandidateScoreSummary(candidate.getId()));
        }

        leaderboard.sort((a, b) -> {
            if (a.getFinalScore() == null && b.getFinalScore() == null) return 0;
            if (a.getFinalScore() == null) return 1;
            if (b.getFinalScore() == null) return -1;
            return Double.compare(b.getFinalScore(), a.getFinalScore());
        });

        return leaderboard;
    }

    private EvaluationResponseDTO convertToResponseDTO(Evaluation evaluation) {
        return EvaluationResponseDTO.builder()
                .id(evaluation.getId())
                .candidateId(evaluation.getCandidate().getId())
                .candidateName(evaluation.getCandidate().getFullName())
                .contestRoundId(evaluation.getContestRound().getId())
                .contestRoundName(evaluation.getContestRound().getName())
                .score(evaluation.getScore())
                .comments(evaluation.getComments())
                .judgeName(evaluation.getJudgeName())
                .build();
    }
}
