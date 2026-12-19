/**
 * @author: Zeba T A
 * @purpose: Service Interface For Report Genaration
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.time.LocalDate;
import java.util.List;

import com.luminar.dto.CraneReportDto;
import com.luminar.entity.Payment;
import com.luminar.entity.Rental;

public interface ReportService {

	public List<Rental> getRentalReport(LocalDate fromDate, LocalDate toDate, String status);

	public List<Payment> getPaymentReport(LocalDate fromDate, LocalDate toDate, String paymentMode);

	List<CraneReportDto> getCraneReport(LocalDate fromDate, LocalDate toDate);

}
