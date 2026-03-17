package com.rebook.rebookservice.rebookbackend.repository;

import com.rebook.rebookservice.rebookbackend.domain.entity.BookRequest;
import com.rebook.rebookservice.rebookbackend.domain.enums.RequestStatus;
import com.rebook.rebookservice.rebookbackend.domain.enums.RequestType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRequestRepository extends JpaRepository<BookRequest, Long> {

    List<BookRequest> findBySender_IdOrderByRequestedDateDesc(Long senderId);

    List<BookRequest> findBySender_IdAndRequestTypeOrderByRequestedDateDesc(Long senderId, RequestType requestType);

    List<BookRequest> findByReceiver_IdOrderByRequestedDateDesc(Long receiverId);

    List<BookRequest> findByReceiver_IdAndRequestTypeOrderByRequestedDateDesc(Long receiverId, RequestType requestType);

    boolean existsByBook_IdAndSender_IdAndStatusIn(Long bookId, Long senderId, List<RequestStatus> statuses);

    List<BookRequest> findByBook_IdAndStatus(Long bookId, RequestStatus status);
}
