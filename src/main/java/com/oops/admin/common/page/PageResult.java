package com.oops.admin.common.page;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页响应结果
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private List<T> records;
    private long total;
    private int page;
    private int size;
    private int pages;

    /**
     * 从 Spring Data Page 构建分页结果
     *
     * @param springPage Spring Data 分页对象
     * @param <T>        数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(final Page<T> springPage) {
        return new PageResult<>(springPage.getContent(), springPage.getTotalElements(),
                springPage.getNumber() + 1, springPage.getSize(), springPage.getTotalPages());
    }

    /**
     * 从 Spring Data Page 构建分页结果，并转换数据类型
     *
     * @param springPage Spring Data 分页对象
     * @param converter  转换函数
     * @param <S>        源类型
     * @param <T>        目标类型
     * @return 分页结果
     */
    public static <S, T> PageResult<T> of(final Page<S> springPage, final Function<S, T> converter) {
        final List<T> records = springPage.getContent().stream().map(converter).collect(Collectors.toList());
        return new PageResult<>(records, springPage.getTotalElements(),
                springPage.getNumber() + 1, springPage.getSize(), springPage.getTotalPages());
    }
}
