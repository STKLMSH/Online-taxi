package com.taxi.data;

public final class TaxiDataNotFoundException extends TaxiDataException {

    public  TaxiDataNotFoundException(String file) {
        super("Не найден файл с данными: " + file, null);
    }
}