package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.model.Cabbie;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CabbieMapper {

    @Mapping(source = "accountId",target = "id")
    Cabbie toCabbie(CabbieRequest cabbieRequest);

    @Mapping(source = "id",target = "accountId")
    CabbieResponse toCabbieResponse(Cabbie cabbie);

}
