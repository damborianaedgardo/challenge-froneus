package com.froneus.dinosaur.adapter.in.scheduler;

import com.froneus.dinosaur.application.port.in.RefreshDinosaurStatusesUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DinosaurStatusSchedulerTest {

    @Mock
    private RefreshDinosaurStatusesUseCase refreshDinosaurStatusesUseCase;

    @InjectMocks
    private DinosaurStatusScheduler scheduler;

    @Test
    void shouldExecuteRefreshOnSchedule() {
        when(refreshDinosaurStatusesUseCase.refreshStatuses()).thenReturn(2);

        scheduler.updateStatuses();

        verify(refreshDinosaurStatusesUseCase).refreshStatuses();
    }
}
