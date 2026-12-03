package com.onclass.ms_person.infrastructure.adapter.webclient.repository;

import com.onclass.ms_person.domain.exception.BusinessException;
import com.onclass.ms_person.domain.exception.ErrorCode;
import com.onclass.ms_person.domain.model.Bootcamp;
import com.onclass.ms_person.domain.repository.BootcampRepository;
import com.onclass.ms_person.infrastructure.adapter.webclient.dto.BootcampRequestDto;
import com.onclass.ms_person.infrastructure.adapter.webclient.dto.BootcampResponseDto;
import com.onclass.ms_person.infrastructure.adapter.webclient.dto.ErrorResponseDto;
import com.onclass.ms_person.infrastructure.adapter.webclient.mapper.BootcampResponseDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BootcampRepositoryImpl implements BootcampRepository {

    private static final String GET_BOOTCAMP_BY_IDS = "/api/v1/bootcamps/by-ids";

    private final WebClient bootcampWebClient;
    private final BootcampResponseDtoMapper bootcampResponseDtoMapper;

    @Override
    public Flux<Bootcamp> findBootcampsByIds(List<Long> bootcampIds) {
        BootcampRequestDto bootcampRequestDto = new BootcampRequestDto(bootcampIds);

        return bootcampWebClient.post()
            .uri(GET_BOOTCAMP_BY_IDS)
            .bodyValue(bootcampRequestDto)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, clientResponse ->
                clientResponse.bodyToMono(ErrorResponseDto.class)
                    .flatMap(errorBody -> Mono.error(
                        new BusinessException(ErrorCode.GET_BOOTCAMPS_BY_ID_ERROR, errorBody.getDescription())
                    )))
            .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                Mono.error(new BusinessException(ErrorCode.BOOTCAMP_SERVICE_UNAVAILABLE)))
            .bodyToFlux(BootcampResponseDto.class)
            .map(bootcampResponseDtoMapper::toDomain);
    }
}