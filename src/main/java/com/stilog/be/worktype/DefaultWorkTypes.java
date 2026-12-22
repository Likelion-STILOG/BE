package com.stilog.be.worktype;

import com.stilog.be.user.Job;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** 직군별 기본 작업 유형. 기획(IA)의 표가 바뀌면 여기만 고친다. */
final class DefaultWorkTypes {

    private DefaultWorkTypes() {
    }

    /** 내 직군을 맨 앞에 두고 모든 직군의 유형을 돌려준다. */
    static List<DefaultWorkTypeGroup> groups(Job mine) {
        return Arrays.stream(Job.values())
                .sorted(Comparator.comparing(job -> job != mine))
                .map(job -> new DefaultWorkTypeGroup(job, typesOf(job)))
                .toList();
    }

    static boolean contains(String name) {
        return Arrays.stream(Job.values()).anyMatch(job -> typesOf(job).contains(name));
    }

    private static List<String> typesOf(Job job) {
        return switch (job) {
            case STUDENT -> List.of("과제", "공부", "팀 프로젝트", "공모전");
            case DEVELOPER -> List.of("기능 개발", "버그 수정", "코드 리뷰", "기술 조사", "개인 프로젝트");
            case DESIGNER -> List.of("시안 제작", "레퍼런스 리서치", "프로토타입", "포트폴리오 제작");
            case MARKETER -> List.of("캠페인 기획", "콘텐츠 제작", "성과 분석", "시장 조사");
            case EDUCATOR -> List.of("수업 준비", "교안 제작", "평가·채점", "연구", "개인 공부");
            case ETC -> List.of("프로젝트", "학습", "문서 작성", "기획·조사");
        };
    }
}
