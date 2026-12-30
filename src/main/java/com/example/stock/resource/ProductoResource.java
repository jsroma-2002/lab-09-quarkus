package com.example.stock.resource;

import com.example.stock.dto.StockProductoResponse;
import com.example.stock.entity.Producto;
import com.example.stock.repository.ProductoRepository;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/productos")
@Produces(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    ProductoRepository productoRepository;

    @GET
    public List<Producto> listarProductos() {
        return productoRepository.listAll();
    }

    @GET
    @Path("/{sku}/stock")
    public StockProductoResponse consultarStockPorSku(@PathParam("sku") String sku) {
        Producto producto = productoRepository.buscarPorSku(sku)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + sku));

        return new StockProductoResponse(
                producto.getSku(),
                producto.getNombre(),
                producto.getStock(),
                producto.getPrecio()
        );
    }

    @GET
    @Path("/stock-bajo/{umbral}")
    public List<StockProductoResponse> listarStockBajo(@PathParam("umbral") Integer umbral) {
        // Completar el método para listar productos con stock bajo un umbral
        return productoRepository
                .listarConStockMenorIgualA(umbral)
                .stream()
                .map(producto -> new StockProductoResponse(
                        producto.getSku(),
                        producto.getNombre(),
                        producto.getStock(),
                        producto.getPrecio()
                ))
                .toList();
    }

    @GET
    @Path("/disponibles")
    public List<StockProductoResponse> listarProductosDisponibles() {
        // Lista de productos cuyo stock sea mayor a cero en formato JSON.
        return productoRepository
                .list("stock > 0")
                .stream()
                .map(producto -> new StockProductoResponse(
                        producto.getSku(),
                        producto.getNombre(),
                        producto.getStock(),
                        producto.getPrecio()
                ))
                .toList();
    }

    @GET
    @Path("/agotados")
    public List<StockProductoResponse> listarProductosAgotados() {
        // Lista de productos cuyo stock sea igual a cero; si no hay registros, retorna lista vacía.
        return productoRepository
                .list("stock = 0")
                .stream()
                .map(producto -> new StockProductoResponse(
                        producto.getSku(),
                        producto.getNombre(),
                        producto.getStock(),
                        producto.getPrecio()
                ))
                .toList();
    }
}
