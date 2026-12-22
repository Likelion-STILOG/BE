package com.stilog.be.work;

import io.swagger.v3.oas.annotations.media.Schema;
import com.stilog.be.link.LinkUrl;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(example = """
        {"name":"발표 준비","type":"과제","goal":"초안 완성"}
        """)
public record WorkCreateRequest(
        @NotBlank(message = "작업명을 입력해 주세요.")
        @Size(max = 100, message = "작업명은 100자 이하여야 합니다.")
        String name,

        @NotBlank(message = "작업 유형을 선택해 주세요.")
        @Size(max = 30, message = "작업 유형은 30자 이하여야 합니다.")
        String type,

        @NotBlank(message = "작업 목표를 입력해 주세요.")
        @Size(max = 500, message = "작업 목표는 500자 이하여야 합니다.")
        String goal,

        @Size(max = 20, message = "링크는 20개까지 등록할 수 있습니다.")
        List<@NotNull(message = "링크를 확인해 주세요.") @Valid WorkLink> links
) {

    /** 작업을 등록할 때 넣는 링크. 분류는 항상 '작업'이다. */
    public record WorkLink(
            @NotBlank(message = "링크 이름을 입력해 주세요.")
            @Size(max = 100, message = "링크 이름은 100자 이하여야 합니다.")
            String name,

            @LinkUrl
            String url
    ) {
    }
}
