package cl.isaflor.isaflor;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import cl.isaflor.isaflor.model.Categoria;
import cl.isaflor.isaflor.model.Imagen;
import cl.isaflor.isaflor.model.Producto;
import cl.isaflor.isaflor.repository.CategoriaRepository;
import cl.isaflor.isaflor.repository.ImagenRepository;
import cl.isaflor.isaflor.repository.ProductoRepository;
import cl.isaflor.isaflor.service.ProductoService;

@SpringBootTest
@Transactional
class ProductoEliminacionIntegrationTest {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ImagenRepository imagenRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void eliminarProductoConImagenesEliminaAmbosRegistros() {
        Producto producto = guardarProducto();
        Imagen imagen = new Imagen();
        imagen.setProducto(producto);
        imagen.setNombre("producto.jpg");
        imagen.setUrlImagen("https://example.test/producto.jpg");
        imagen = imagenRepository.saveAndFlush(imagen);

        productoService.eliminarProducto(producto.getIdProducto());
        imagenRepository.flush();
        productoRepository.flush();

        assertFalse(imagenRepository.findById(imagen.getIdImagen()).isPresent());
        assertFalse(productoRepository.findById(producto.getIdProducto()).isPresent());
    }

    @Test
    void eliminarProductoSinImagenesEliminaElProducto() {
        Producto producto = guardarProducto();

        productoService.eliminarProducto(producto.getIdProducto());
        productoRepository.flush();

        assertFalse(productoRepository.findById(producto.getIdProducto()).isPresent());
    }

    private Producto guardarProducto() {
        Categoria categoria = new Categoria();
        categoria.setNombreCategoria("Categoria de prueba");
        categoria = categoriaRepository.save(categoria);

        Producto producto = new Producto();
        producto.setCodigoProducto("TEST-DEL");
        producto.setNombreProducto("Producto de prueba");
        producto.setDescripcion("Producto para probar eliminacion");
        producto.setPrecioProducto(new BigDecimal("10.00"));
        producto.setEnOferta(false);
        producto.setStockProducto(2);
        producto.setStockCritico(1);
        producto.setCategoria(categoria);

        return productoRepository.saveAndFlush(producto);
    }
}
