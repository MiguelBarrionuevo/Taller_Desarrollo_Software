package com.library.book.mapper;

import com.library.BookDto;
import com.library.book.model.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    Book dtoToEntity(BookDto dto);

    BookDto entityToDto(Book entity);
}
