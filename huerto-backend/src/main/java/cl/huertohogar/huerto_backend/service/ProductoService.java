
package cl.huertohogar.huerto_backend.service;

import cl.huertohogar.huerto_backend.dto.ProductoDTO;
import cl.huertohogar.huerto_backend.entity.Categoria;
import cl.huertohogar.huerto_backend.entity.Producto;
import cl.huertohogar.huerto_backend.repository.CategoriaRepository;
import cl.huertohogar.huerto_backend.repository.ProductoRepository;
import cl.huertohogar.huerto_backend.repository.DetalleBoletaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.huertohogar.huerto_backend.repository.DetalleBoletaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            DetalleBoletaRepository detalleBoletaRepository) {

        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detalleBoletaRepository = detalleBoletaRepository;
    }

    // GET: Listar todos los productos
    public List<ProductoDTO> listar() {

        return productoRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    // GET: Buscar un producto por ID
    public Optional<ProductoDTO> buscarPorId(Long id) {

        return productoRepository.findById(id)
                .map(this::convertirADTO);
    }

    // POST: Crear producto en MySQL
    @Transactional
    public ProductoDTO crear(ProductoDTO datos) {

        Producto producto = convertirAEntidad(datos);

        // Buscar o crear la categoria
        String nombreCategoria = datos.categoria().trim();

        Categoria categoria =
                obtenerOCrearCategoria(nombreCategoria);

        // Guardar el nombre y la relacion
        producto.setCategoria(nombreCategoria);
        producto.setCategoriaEntidad(categoria);

        Producto guardado = productoRepository.save(producto);

        return convertirADTO(guardado);
    }

    // PUT: Actualizar producto en MySQL
    @Transactional
    public Optional<ProductoDTO> actualizar(
            Long id, ProductoDTO datos) {

        return productoRepository.findById(id)
                .map(producto -> {

                    producto.setNombre(datos.nombre());
                    producto.setPrecio(datos.precio());
                    producto.setDescripcion(datos.descripcion());
                    producto.setImagen(datos.imagen());
                    producto.setOferta(datos.oferta());
                    producto.setDescuento(datos.descuento());
                    producto.setStock(datos.stock());

                    // Actualizar tambien la categoria
                    String nombreCategoria =
                            datos.categoria().trim();

                    Categoria categoria =
                            obtenerOCrearCategoria(nombreCategoria);

                    producto.setCategoria(nombreCategoria);
                    producto.setCategoriaEntidad(categoria);

                    Producto actualizado =
                            productoRepository.save(producto);

                    return convertirADTO(actualizado);
                });
    }

    // DELETE: Eliminar producto de MySQL
    @Transactional
    public Optional<ProductoDTO> eliminar(Long id) {

        return productoRepository.findById(id)
                .map(producto -> {

                    ProductoDTO eliminado =
                            convertirADTO(producto);
                    if (detalleBoletaRepository.existsByProducto_Id(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "No se puede eliminar: el producto tiene ventas registradas");
                    }

                    productoRepository.delete(producto);

                    return eliminado;
                });
    }

    // Buscar categoria o crearla si no existe
    private Categoria obtenerOCrearCategoria(String nombre) {

        return categoriaRepository
                .findByNombreIgnoreCase(nombre)
                .orElseGet(() -> {

                    Categoria nuevaCategoria = new Categoria();

                    nuevaCategoria.setNombre(nombre);

                    return categoriaRepository.save(nuevaCategoria);
                });
    }

    // Convertir DTO a Entity
    private Producto convertirAEntidad(ProductoDTO datos) {

        Producto producto = new Producto();

        producto.setNombre(datos.nombre());
        producto.setPrecio(datos.precio());
        producto.setCategoria(datos.categoria());
        producto.setDescripcion(datos.descripcion());
        producto.setImagen(datos.imagen());
        producto.setOferta(datos.oferta());
        producto.setDescuento(datos.descuento());
        producto.setStock(datos.stock());

        return producto;
    }

    // Convertir Entity a DTO
    private ProductoDTO convertirADTO(Producto producto) {

        return new ProductoDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getCategoria(),
                producto.getDescripcion(),
                producto.getImagen(),
                producto.getOferta(),
                producto.getDescuento(),
                producto.getStock()
        );
    }
}
