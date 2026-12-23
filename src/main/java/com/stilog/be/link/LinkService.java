package com.stilog.be.link;

import com.stilog.be.global.error.ApiException;
import com.stilog.be.global.error.ErrorCode;
import com.stilog.be.work.Work;
import com.stilog.be.work.WorkService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LinkService {

    private final LinkRepository linkRepository;
    private final WorkService workService;

    public LinkService(LinkRepository linkRepository, WorkService workService) {
        this.linkRepository = linkRepository;
        this.workService = workService;
    }

    @Transactional(readOnly = true)
    public List<LinkResponse> getAll(Long userId, Long workId) {
        workService.getWork(userId, workId);
        return linkRepository.findAllByWorkId(workId).stream()
                .map(LinkResponse::from)
                .toList();
    }

    @Transactional
    public LinkResponse create(Long userId, Long workId, LinkRequest request) {
        Work work = workService.lockOwned(userId, workId);
        return LinkResponse.from(linkRepository.save(
                new Link(work, request.name().trim(), request.url(), request.category())));
    }

    @Transactional
    public LinkResponse update(Long userId, Long linkId, LinkRequest request) {
        Link link = find(userId, linkId);
        link.update(request.name().trim(), request.url(), request.category());
        return LinkResponse.from(link);
    }

    @Transactional
    public void delete(Long userId, Long linkId) {
        linkRepository.delete(find(userId, linkId));
    }

    private Link find(Long userId, Long linkId) {
        return linkRepository.findByIdAndUserId(linkId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.LINK_NOT_FOUND));
    }
}
