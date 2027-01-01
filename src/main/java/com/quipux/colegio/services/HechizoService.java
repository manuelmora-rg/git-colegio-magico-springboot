package com.quipux.colegio.services;

import com.quipux.colegio.manager.HechizoManager;
import com.quipux.colegio.models.HechizoEntity;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

// @Path define la ruta principal del recurso REST: /api/hechizos (Jersey usa el prefijo /api).
@Path("/hechizos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Component
@Tag(name = "Hechizos", description = "Operaciones para gestionar los hechizos del colegio")
public class HechizoService {

    @Autowired
    private HechizoManager hechizoManager;

    // @POST crea un nuevo hechizo. Si el Manager lanza una excepción de validación,
    // se captura y se responde con HTTP 400; si todo va bien, se responde con HTTP 201.
    @POST
    public Response crearHechizo(HechizoEntity hechizo) {
        try {
            HechizoEntity creado = hechizoManager.registrarHechizo(hechizo);
            return Response.status(Response.Status.CREATED).entity(creado).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // @GET consulta hechizos filtrando por tipo, por ejemplo: /api/hechizos?tipo=Fuego
    @GET
    public Response buscarPorTipo(@QueryParam("tipo") String tipo) {
        List<HechizoEntity> lista = hechizoManager.buscarMagia(tipo);
        return Response.ok(lista).build();
    }
}
