package com.ferreiradev.sistemamercado.client.mapper;

import com.ferreiradev.sistemamercado.client.Client;
import com.ferreiradev.sistemamercado.client.dto.ClientDetailResponse;
import com.ferreiradev.sistemamercado.client.dto.ClientResponse;
import com.ferreiradev.sistemamercado.client.dto.ClientStatusResponse;
import com.ferreiradev.sistemamercado.client.dto.ClientSummaryResponse;
import com.ferreiradev.sistemamercado.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientMapper {

   ClientResponse toResponse(Client client);

   // detalhe, create e update
   @Mapping(target = "id", source = "client.id")
   @Mapping(target = "name", source = "client.name")
   @Mapping(target = "createdBy", source = "creator")
   @Mapping(target = "updatedBy", source = "updater")
   ClientDetailResponse toDetailResponse(Client client,
                                         ClientDetailResponse.AuditUser creator,
                                         ClientDetailResponse.AuditUser updater);

   ClientDetailResponse.AuditUser toAuditUser(User user);

   ClientStatusResponse toStatusResponse(Client client);

   ClientSummaryResponse toSummaryResponse(Client client);
}
