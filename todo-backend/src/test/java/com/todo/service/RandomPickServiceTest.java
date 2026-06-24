package com.todo.service;

import com.todo.dto.RandomPickDto;
import com.todo.entity.RandomPickItem;
import com.todo.exception.BusinessException;
import com.todo.mapper.RandomPickItemMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RandomPickServiceTest {

    @Mock RandomPickItemMapper randomPickItemMapper;
    @InjectMocks RandomPickService randomPickService;

    @Test
    void save_validInput_parsesUppercaseAndDeduplicates() {
        when(randomPickItemMapper.selectList(any())).thenReturn(List.of(
                item(1L, "SSNI-671", false),
                item(2L, "ABP-123", false)
        ));

        RandomPickDto.PoolResponse result = randomPickService.save(7L, "ssni-671、ABP-123、SSNI-671");

        ArgumentCaptor<RandomPickItem> captor = ArgumentCaptor.forClass(RandomPickItem.class);
        verify(randomPickItemMapper).delete(any());
        verify(randomPickItemMapper, org.mockito.Mockito.times(2)).insert(captor.capture());
        assertThat(captor.getAllValues()).extracting(RandomPickItem::getCode)
                .containsExactly("SSNI-671", "ABP-123");
        assertThat(result.total()).isEqualTo(2);
        assertThat(result.remaining()).isEqualTo(2);
    }

    @Test
    void save_invalidCode_throws() {
        assertThatThrownBy(() -> randomPickService.save(7L, "SSNI671"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无效番号格式");

        verify(randomPickItemMapper, never()).delete(any());
        verify(randomPickItemMapper, never()).insert(any(RandomPickItem.class));
    }

    @Test
    void pick_oneRemaining_marksPickedAndReturnsRemaining() {
        RandomPickItem candidate = item(9L, "IPX-456", false);
        when(randomPickItemMapper.selectList(any())).thenReturn(List.of(candidate));

        RandomPickDto.PickResponse result = randomPickService.pick(7L);

        assertThat(result.item().getCode()).isEqualTo("IPX-456");
        assertThat(result.item().getPicked()).isTrue();
        assertThat(result.remaining()).isZero();
        verify(randomPickItemMapper).updateById(candidate);
    }

    @Test
    void pick_emptyPool_throws() {
        when(randomPickItemMapper.selectList(any())).thenReturn(List.of());

        assertThatThrownBy(() -> randomPickService.pick(7L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("随机池为空");
    }

    private RandomPickItem item(Long id, String code, boolean picked) {
        return RandomPickItem.builder()
                .id(id)
                .userId(7L)
                .code(code)
                .picked(picked)
                .build();
    }
}
