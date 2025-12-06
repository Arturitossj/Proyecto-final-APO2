package repository;

import model.LibraryData;

public interface IMusicRepository {
    void guardar(LibraryData datos);
    LibraryData cargar();
}