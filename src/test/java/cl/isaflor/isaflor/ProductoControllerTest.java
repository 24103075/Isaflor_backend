package cl.isaflor.isaflor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import cl.isaflor.isaflor.controller.ProductoController;
import cl.isaflor.isaflor.dto.ProductoDTO;
import cl.isaflor.isaflor.model.Producto;
import cl.isaflor.isaflor.service.ProductoService;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    @Test
    void actualizarAsociaLaCategoriaRecibidaEnElDto() {
        ProductoDTO datos = new ProductoDTO();
        datos.setCodigoProducto("FLOR001");
        datos.setNombreProducto("Ramo de rosas");
        datos.setDescripcion("Ramo de rosas rojas");
        datos.setPrecioProducto(new BigDecimal("18990"));
        datos.setEnOferta(true);
        datos.setPrecioOferta(new BigDecimal("15192"));
        datos.setStockProducto(5);
        datos.setStockCritico(5);
        datos.setIdCategoria(1);

        ProductoDTO actualizado = new ProductoDTO();
        when(productoService.actualizarProducto(eq(1), org.mockito.ArgumentMatchers.any(Producto.class)))
                .thenReturn(actualizado);

        ResponseEntity<?> respuesta = productoController.actualizar(1, datos);

        ArgumentCaptor<Producto> productoCaptor = ArgumentCaptor.forClass(Producto.class);
        verify(productoService).actualizarProducto(eq(1), productoCaptor.capture());
        assertEquals(1, productoCaptor.getValue().getCategoria().getIdCategoria());
        assertEquals(actualizado, respuesta.getBody());
    }
}
