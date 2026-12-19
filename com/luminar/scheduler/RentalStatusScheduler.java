package com.luminar.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.luminar.service.RentalService;

@Component
public class RentalStatusScheduler {
	
	private final RentalService rentalService;

    public RentalStatusScheduler(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @Scheduled(
        cron = "0 */5 * * * *",
        zone = "Asia/Kolkata"
    )
    public void updateRentalStatuses() {

        rentalService.updateRentalStatuses();
    }

}
