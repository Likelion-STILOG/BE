package com.stilog.be.link;

public record LinkResponse(Long id, String name, String url, LinkCategory category) {

    public static LinkResponse from(Link link) {
        return new LinkResponse(link.getId(), link.getName(), link.getUrl(), link.getCategory());
    }
}
