package ru.fa.sportrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Ограничение параметров сортировки белым списком полей и направлений.
 */
@Component
public class SortParser {

    /**
     * Сопоставляет параметры сортировки с белым списком допустимых полей и направлений; при отсутствии совпадения используется поле по умолчанию.
     */
    public Sort parse(String property, String direction, Set<String> allowedProperties,
                      String defaultProperty) {
        String safeProperty = property != null && allowedProperties.contains(property)
                ? property : defaultProperty;
        Sort.Direction safeDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(safeDirection, safeProperty);
    }
}
