package com.technokratos.agona.repository.projection;

import com.technokratos.agona.enums.SeatClass;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SeatClassCount {
    private final SeatClass seatClass;
    private final Long count;
}
