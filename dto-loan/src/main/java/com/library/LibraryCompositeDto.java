package com.library;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "DTO compuesto que agrega información de libro, préstamos, registros y notificaciones")
public class LibraryCompositeDto {
    
    @Schema(description = "Información del libro")
    private BookDto book;
    
    @Schema(description = "Lista de préstamos asociados al libro")
    private List<LoanDto> loans;
    
    @Schema(description = "Información de registros relacionados")
    private List<Object> registrations;
    
    @Schema(description = "Notificaciones relacionadas")
    private List<Object> notifications;

    @Schema(description = "Dirección del servicio")
    private String serviceAddress;

    public LibraryCompositeDto() {
    }

    public LibraryCompositeDto(BookDto book, List<LoanDto> loans, List<Object> registrations, List<Object> notifications, String serviceAddress) {
        this.book = book;
        this.loans = loans;
        this.registrations = registrations;
        this.notifications = notifications;
        this.serviceAddress = serviceAddress;
    }

    public BookDto getBook() {
        return book;
    }

    public void setBook(BookDto book) {
        this.book = book;
    }

    public List<LoanDto> getLoans() {
        return loans;
    }

    public void setLoans(List<LoanDto> loans) {
        this.loans = loans;
    }

    public List<Object> getRegistrations() {
        return registrations;
    }

    public void setRegistrations(List<Object> registrations) {
        this.registrations = registrations;
    }

    public List<Object> getNotifications() {
        return notifications;
    }

    public void setNotifications(List<Object> notifications) {
        this.notifications = notifications;
    }

    public String getServiceAddress() {
        return serviceAddress;
    }

    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }
}
