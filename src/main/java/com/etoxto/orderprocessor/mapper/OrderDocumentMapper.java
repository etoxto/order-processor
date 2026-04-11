package com.etoxto.orderprocessor.mapper;

import com.etoxto.orderprocessor.entity.OrderDocumentRequest;
import com.etoxto.orderprocessor.entity.OrderDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderDocumentMapper {

    OrderDocument toOrderDocument(OrderDocumentRequest orderDocumentRequest);
}
