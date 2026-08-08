package com.hireflow.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.RatingDTO;
import com.hireflow.entities.Project;
import com.hireflow.entities.Rating;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.RatingRepository;
import com.hireflow.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventPublisher eventPublisher;

    @Transactional
    public RatingDTO.Response rate(Long currentUserId, Long projectId, RatingDTO.CreateRequest dto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Completed".equals(project.getStatus())) {
            throw new ApiException("Ratings can only be submitted once the project is Completed.");
        }

        Long clientId = project.getClient() != null ? project.getClient().getId() : null;
        Long freelancerId = project.getFreelancer() != null ? project.getFreelancer().getId() : null;

        Long rateeId;
        if (currentUserId.equals(clientId)) {
            rateeId = freelancerId;
        } else if (currentUserId.equals(freelancerId)) {
            rateeId = clientId;
        } else {
            throw new ApiException("Only the client or freelancer on this project can leave a rating.", HttpStatus.FORBIDDEN);
        }

        if (rateeId == null) {
            throw new ApiException("The other party on this project could not be determined.");
        }

        if (ratingRepository.existsByProjectIdAndRaterId(projectId, currentUserId)) {
            throw new ApiException("You have already rated this project.", HttpStatus.CONFLICT);
        }

        User rater = userRepository.getReferenceById(currentUserId);
        User ratee = userRepository.getReferenceById(rateeId);

        Rating rating = new Rating();
        rating.setScore(dto.getScore());
        rating.setComment(dto.getComment() != null ? dto.getComment().trim() : null);
        rating.setProject(project);
        rating.setRater(rater);
        rating.setRatee(ratee);

        ratingRepository.save(rating);

        eventPublisher.publish(new HireFlowEvent("rating.submitted", currentUserId, projectId, null)
                .put("rateeId", rateeId)
                .put("score", dto.getScore()));

        return mapToDto(rating);
    }

    public List<RatingDTO.Response> getForUser(Long userId) {
        return ratingRepository.findByRateeIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<RatingDTO.Response> getGivenByUser(Long userId) {
        return ratingRepository.findByRaterIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public RatingDTO.UserRatingSummary getSummaryForUser(Long userId) {
        Double avg = ratingRepository.findAverageScoreForUser(userId);
        long count = ratingRepository.countByRateeId(userId);

        RatingDTO.UserRatingSummary summary = new RatingDTO.UserRatingSummary();
        summary.setUserId(userId);
        summary.setAverageScore(avg != null ? Math.round(avg * 10.0) / 10.0 : null);
        summary.setTotalRatings(count);
        return summary;
    }

    public boolean canRate(Long currentUserId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Completed".equals(project.getStatus())) {
            return false;
        }
        Long clientId = project.getClient() != null ? project.getClient().getId() : null;
        Long freelancerId = project.getFreelancer() != null ? project.getFreelancer().getId() : null;

        boolean isParty = currentUserId.equals(clientId) || currentUserId.equals(freelancerId);
        if (!isParty) return false;

        return !ratingRepository.existsByProjectIdAndRaterId(projectId, currentUserId);
    }

    private RatingDTO.Response mapToDto(Rating r) {
        RatingDTO.Response dto = new RatingDTO.Response();
        dto.setId(r.getId());
        dto.setScore(r.getScore());
        dto.setComment(r.getComment());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setProjectId(r.getProject().getId());
        dto.setProjectTitle(r.getProject().getTitle());
        dto.setRaterId(r.getRater().getId());
        dto.setRaterName(r.getRater().getFullName());
        dto.setRateeId(r.getRatee().getId());
        dto.setRateeName(r.getRatee().getFullName());
        return dto;
    }
}
