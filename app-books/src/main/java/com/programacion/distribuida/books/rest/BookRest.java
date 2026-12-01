package com.programacion.distribuida.books.rest;

import com.programacion.distribuida.books.dtos.BookDto;

import com.programacion.distribuida.books.services.impl.BookServicesImpl;
import com.programacion.distribuida.books.services.interfaces.BookService;
import io.quarkus.runtime.annotations.ConfigDocFilename;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
@Transactional
public class BookRest {
    private final BookService bookRepository;

    @Inject
    public BookRest(BookServicesImpl bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GET
    public List<BookDto> findAll() {
        return bookRepository.findAll();

    }

    @GET
    @Path("/{isbn}")
    public BookDto getById(@PathParam("isbn") String isbn) {
        return bookRepository.findByIdOptional(isbn).get();

    }

    @GET
    @Path("/test")
    public String test(){
        Stork stork = Stork.getInstance();
        //Imprimir el contenido del registro de stork
        Map<String, Service> services = stork.getServices();

        services.forEach((name, service)->{
            System.out.println("----------------");
            System.out.println("Service: " + name);
            System.out.println("Service: " + service);
            service.getInstances()
                    .subscribe()
                    .with(list->{
                        for (var it: list) {
                            System.out.println("Instance: " + it + ":" + it.getPort());
                        }
                    });

        });

        Service service = stork.getService("app-authors");
        List<ServiceInstance> instances = service.getInstances().await().indefinitely();

        ServiceInstance serviceInstance = service.getLoadBalancer()
                .selectServiceInstance(instances);
        System.out.println("Select instance: " + serviceInstance.getHost() + ":" + serviceInstance.getPort());
        return "Test";
    }

}