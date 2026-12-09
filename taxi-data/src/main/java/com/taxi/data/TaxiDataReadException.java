package com.taxi.data;

import java.io.IOException;

public final class TaxiDataReadException extends TaxiDataException {

    public  TaxiDataReadException(String file, IOException cause) {
        super("Ошибка чтения файла с данными: " + file, cause);
    }
}