package com.ferreiradev.sistemamercado.client.mapper;

import com.ferreiradev.sistemamercado.client.Client;
import com.ferreiradev.sistemamercado.client.dto.*;
import com.ferreiradev.sistemamercado.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientMapper {
   AuditUser toAuditUser(User user);

   ClientResponse toResponse(Client client);

   @Mapping(target = "id", source = "client.id")
   @Mapping(target = "name", source = "client.name")
   @Mapping(target = "createdBy", source = "creator")
   @Mapping(target = "updatedBy", source = "updater")
   ClientDetailResponse toDetailResponse(Client client, AuditUser creator, AuditUser updater);

   ClientStatusResponse toStatusResponse(Client client);

   ClientSummaryResponse toSummaryResponse(Client client);

   @Mapping(target = "id", source = "client.id")
   @Mapping(target = "name", source = "client.name")
   @Mapping(target = "updatedBy", source = "updater")
   ClientCreditLimitResponse toCreditLimitResponse(Client client, AuditUser updater);
}
