package com.quipux.colegio.manager;

import com.quipux.colegio.dao.HechizoDao;
import com.quipux.colegio.models.HechizoEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service marca esta clase como el "cerebro" con las reglas de negocio.
// @Transactional garantiza que, si ocurre un error, se deshagan los cambios en la base de datos.
@Service
@Transactional
public class HechizoManagerImpl implements HechizoManager {

    @Autowired
    private HechizoDao hechizoDao;

    @Override
    public HechizoEntity registrarHechizo(HechizoEntity hechizo) throws Exception {
        // Regla 1: la magia oscura está prohibida en el colegio.
        // Se comprueba primero porque una prueba entrega solo el tipoMagia (con nombre nulo)
        // y espera exactamente este mensaje de error.
        if ("Oscura".equals(hechizo.getTipoMagia())) {
            throw new Exception("Magia prohibida en el colegio");
        }

        // Regla 2: el nombre es obligatorio y no puede quedar vacío ni con solo espacios.
        if (hechizo.getNombre() == null || hechizo.getNombre().trim().isEmpty()) {
            throw new Exception("Nombre invalido");
        }

        return hechizoDao.guardarHechizo(hechizo);
    }

    @Override
    public List<HechizoEntity> buscarMagia(String tipoMagia) {
        return hechizoDao.buscarPorTipo(tipoMagia);
    }
}
