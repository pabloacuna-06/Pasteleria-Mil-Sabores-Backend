package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.CrearOrdenRequest;
import cl.duoc.pasteleria.dto.ItemOrdenRequest;
import cl.duoc.pasteleria.model.DetalleOrden;
import cl.duoc.pasteleria.model.EstadoOrden;
import cl.duoc.pasteleria.model.Orden;
import cl.duoc.pasteleria.model.Producto;
import cl.duoc.pasteleria.model.Usuario;
import cl.duoc.pasteleria.repository.OrdenRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioService usuarioService;

    public OrdenService(OrdenRepository ordenRepository,
                        ProductoRepository productoRepository,
                        UsuarioService usuarioService) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public Orden crear(String email, CrearOrdenRequest datos) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        Orden orden = new Orden();
        orden.setFecha(LocalDateTime.now());
        orden.setEstado(EstadoOrden.PENDIENTE);
        orden.setUsuario(usuario);
        orden.setDireccion(datos.getDireccion().trim());
        orden.setFormaEntrega(datos.getFormaEntrega().trim());

        int total = 0;
        for (ItemOrdenRequest item : datos.getItems()) {
            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new NoSuchElementException("Producto no encontrado"));

            int subtotal = producto.getPrecio() * item.getCantidad();
            DetalleOrden detalle = new DetalleOrden();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(item.getCantidad());
            detalle.setSubtotal(subtotal);
            orden.agregarDetalle(detalle);
            total += subtotal;
        }

        orden.setTotal(total);
        return ordenRepository.save(orden);
    }

    public List<Orden> listarDelCliente(String email) {
        return ordenRepository.findByUsuarioEmailOrderByFechaDesc(email);
    }

    public List<Orden> listarTodas() {
        return ordenRepository.findAllByOrderByFechaDesc();
    }

    public Orden cambiarEstado(Long id, EstadoOrden estado) {
        Orden orden = ordenRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Orden no encontrada"));
        orden.setEstado(estado);
        return ordenRepository.save(orden);
    }
}
