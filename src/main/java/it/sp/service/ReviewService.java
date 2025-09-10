package it.sp.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import it.sp.model.Review;
import it.sp.repository.ReviewRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public void save(Review review) {
        review.setData(LocalDateTime.now());
        reviewRepository.save(review);
    }

    public List<Review> getUltimeTre() {
        return reviewRepository.findTop3ByOrderByDataDesc();
    }
    
    public List<Review> findAll() {
        return reviewRepository.findAll();
    }
    
    public Review findById(Long id) {
    	return reviewRepository.findById(id).get();
    }
    
    public void delete(Review review) {
    	this.reviewRepository.delete(review);
    }
    
    public void deleteById(Long id) {
        reviewRepository.deleteById(id);
    }
}
