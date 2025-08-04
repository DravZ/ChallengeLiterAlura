package com.dravz.literatura.service;

public interface IConversorDatos {
    <T> T obtenerDatos(String json, Class<T> tClass);
}
