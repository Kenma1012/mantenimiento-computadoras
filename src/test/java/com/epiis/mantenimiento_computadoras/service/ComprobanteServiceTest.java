package com.epiis.mantenimiento_computadoras.service;

import com.epiis.mantenimiento_computadoras.entity.*;
import com.epiis.mantenimiento_computadoras.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComprobanteServiceTest {
    @Mock ComprobanteRepository comprobanteRepository;
    @Mock SolicitudMantenimientoRepository solicitudRepository;
    @Mock ClienteRepository clienteRepository;
    @Mock DetalleSolicitudRepository detalleSolicitudRepository;
    @Mock DetalleComprobanteRepository detalleComprobanteRepository;
    @InjectMocks ComprobanteService service;

    private Cliente cliente(String tipo, String numero, String razon) {
        Usuario usuario = new Usuario();
        usuario.setNombres("Ana");
        usuario.setApellidos("Perez");
        usuario.setCorreo("ana@test.com");
        Cliente cliente = new Cliente();
        cliente.setIdCliente(4L);
        cliente.setUsuario(usuario);
        cliente.setTipoDocumento(tipo);
        cliente.setNumeroDocumento(numero);
        cliente.setRazonSocial(razon);
        cliente.setDireccion("Abancay");
        return cliente;
    }

    private SolicitudMantenimiento solicitud(String estado) {
        Cliente cliente = cliente("DNI", "12345678", null);
        Equipo equipo = new Equipo();
        equipo.setCliente(cliente);
        SolicitudMantenimiento solicitud = new SolicitudMantenimiento();
        solicitud.setIdSolicitud(8L);
        solicitud.setEstado(estado);
        solicitud.setEquipo(equipo);
        return solicitud;
    }

    private DetalleSolicitud detalle() {
        DetalleSolicitud d = new DetalleSolicitud();
        d.setDescripcion("Mantenimiento");
        d.setCantidad(1);
        d.setPrecioUnitario(new BigDecimal("100.00"));
        d.setSubtotal(new BigDecimal("100.00"));
        return d;
    }

    @Test
    void listarTodos_retornaRegistros() {
        when(comprobanteRepository.findAll()).thenReturn(List.of(new Comprobante()));
        assertEquals(1, service.listarTodos().size());
    }

    @Test
    void buscarPorId_inexistenteLanzaExcepcion() {
        when(comprobanteRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarPorId(5L));
    }

    @Test
    void buscarVisible_adminPuedeVerComprobante() {
        Comprobante c = new Comprobante();
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(c));
        var auth = new UsernamePasswordAuthenticationToken("admin", "x",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        assertSame(c, service.buscarVisible(1L, auth));
    }

    @Test
    void buscarVisible_duenoPuedeVerComprobante() {
        Comprobante c = new Comprobante();
        c.setCliente(cliente("DNI", "12345678", null));
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(c));
        var auth = new UsernamePasswordAuthenticationToken("ANA@test.com", "x");
        assertSame(c, service.buscarVisible(1L, auth));
    }

    @Test
    void buscarVisible_otroUsuarioRecibeProhibido() {
        Comprobante c = new Comprobante();
        c.setCliente(cliente("DNI", "12345678", null));
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(c));
        var auth = new UsernamePasswordAuthenticationToken("otro@test.com", "x");
        assertThrows(ResponseStatusException.class, () -> service.buscarVisible(1L, auth));
    }

    @Test
    void listarMisComprobantes_clienteInexistenteLanzaExcepcion() {
        when(clienteRepository.findByUsuario_Correo("x@test.com")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.listarMisComprobantes("x@test.com"));
    }

    @Test
    void emitir_solicitudNoFinalizadaLanzaExcepcion() {
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud("EN_PROCESO")));
        assertThrows(RuntimeException.class, () -> service.emitir(8L, "BOLETA"));
    }

    @Test
    void emitir_tipoNoIndicadoLanzaExcepcion() {
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud("FINALIZADO")));
        assertThrows(RuntimeException.class, () -> service.emitir(8L, null));
    }

    @Test
    void emitir_tipoIncorrectoLanzaExcepcion() {
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud("FINALIZADO")));
        when(comprobanteRepository.existsBySolicitud_IdSolicitudAndEstado(8L, "EMITIDO")).thenReturn(false);
        assertThrows(RuntimeException.class, () -> service.emitir(8L, "TICKET"));
    }

    @Test
    void emitir_boletaSinDetallesLanzaExcepcion() {
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud("FINALIZADO")));
        when(comprobanteRepository.existsBySolicitud_IdSolicitudAndEstado(8L, "EMITIDO")).thenReturn(false);
        when(clienteRepository.findById(4L)).thenReturn(Optional.of(cliente("DNI", "12345678", null)));
        when(detalleSolicitudRepository.findBySolicitud_IdSolicitud(8L)).thenReturn(List.of());
        assertThrows(RuntimeException.class, () -> service.emitir(8L, "BOLETA"));
    }

    @Test
    void emitir_facturaClienteSinRucLanzaExcepcion() {
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud("FINALIZADO")));
        when(comprobanteRepository.existsBySolicitud_IdSolicitudAndEstado(8L, "EMITIDO")).thenReturn(false);
        when(clienteRepository.findById(4L)).thenReturn(Optional.of(cliente("DNI", "12345678", null)));
        assertThrows(RuntimeException.class, () -> service.emitir(8L, "FACTURA"));
    }

    @Test
    void emitir_boletaCorrectamenteCalculaIgvYGuardaDetalle() {
        SolicitudMantenimiento solicitud = solicitud("FINALIZADO");
        Cliente cliente = cliente("DNI", "12345678", null);
        when(solicitudRepository.findById(8L)).thenReturn(Optional.of(solicitud));
        when(comprobanteRepository.existsBySolicitud_IdSolicitudAndEstado(8L, "EMITIDO")).thenReturn(false);
        when(clienteRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(detalleSolicitudRepository.findBySolicitud_IdSolicitud(8L)).thenReturn(List.of(detalle()));
        when(comprobanteRepository.countBySerie("B001")).thenReturn(0L);
        when(comprobanteRepository.save(any(Comprobante.class))).thenAnswer(i -> i.getArgument(0));

        Comprobante resultado = service.emitir(8L, " boleta ");

        assertEquals("B001", resultado.getSerie());
        assertEquals("00000001", resultado.getNumero());
        assertEquals(new BigDecimal("100.00"), resultado.getSubtotal());
        assertEquals(new BigDecimal("18.00"), resultado.getIgv());
        assertEquals(new BigDecimal("118.00"), resultado.getTotal());
        assertEquals("EMITIDO", resultado.getEstado());
        verify(detalleComprobanteRepository).save(any(DetalleComprobante.class));
    }

    @Test
    void anular_cambiaEstadoYGuarda() {
        Comprobante c = new Comprobante();
        c.setEstado("EMITIDO");
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(c));
        when(comprobanteRepository.save(c)).thenReturn(c);
        assertEquals("ANULADO", service.anular(1L).getEstado());
    }

    @Test
    void anular_comprobanteYaAnuladoLanzaExcepcion() {
        Comprobante c = new Comprobante();
        c.setEstado("ANULADO");
        when(comprobanteRepository.findById(1L)).thenReturn(Optional.of(c));
        assertThrows(RuntimeException.class, () -> service.anular(1L));
    }
}
