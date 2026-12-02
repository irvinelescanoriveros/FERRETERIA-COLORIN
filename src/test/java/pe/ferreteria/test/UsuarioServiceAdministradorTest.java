
package pe.ferreteria.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.ferreteria.dao.UsuarioDAO;
import pe.ferreteria.infraestructura.SesionUsuario;
import pe.ferreteria.modelo.Usuario;
import pe.ferreteria.servicio.UsuarioService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas de la regla: nunca debe quedar el sistema sin un administrador activo. */
class UsuarioServiceAdministradorTest {

    @AfterEach
    void limpiarSesion() {
        SesionUsuario.cerrarSesion();
    }

    private Usuario crearUsuario(int id, String rol, boolean activo) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setUsername("usuario" + id);
        usuario.setRol(rol);
        usuario.setActivo(activo);
        return usuario;
    }

    private void iniciarSesionComo(int idUsuario) {
        SesionUsuario.iniciarSesion(crearUsuario(idUsuario, "Administrador", true));
    }

    @Test
    @DisplayName("No se puede desactivar al último administrador activo")
    void noDesactivaAlUltimoAdministrador() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(2)).thenReturn(crearUsuario(2, "Administrador", true));
        when(dao.contarAdministradoresActivos()).thenReturn(1);
        UsuarioService servicio = new UsuarioService(dao);
        iniciarSesionComo(5);

        assertFalse(servicio.cambiarEstado(2, false));
        verify(dao, never()).cambiarEstado(anyInt(), anyBoolean());
    }

    @Test
    @DisplayName("Se puede desactivar un administrador si queda otro activo")
    void desactivaAdministradorSiQuedaOtro() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(2)).thenReturn(crearUsuario(2, "Administrador", true));
        when(dao.contarAdministradoresActivos()).thenReturn(2);
        when(dao.cambiarEstado(2, false)).thenReturn(true);
        UsuarioService servicio = new UsuarioService(dao);
        iniciarSesionComo(1);

        assertTrue(servicio.cambiarEstado(2, false));
        verify(dao).cambiarEstado(2, false);
    }

    @Test
    @DisplayName("Se puede desactivar a un vendedor aunque haya un solo administrador")
    void desactivaVendedorSinAfectarAdministradores() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(3)).thenReturn(crearUsuario(3, "Vendedor", true));
        when(dao.contarAdministradoresActivos()).thenReturn(1);
        when(dao.cambiarEstado(3, false)).thenReturn(true);
        UsuarioService servicio = new UsuarioService(dao);
        iniciarSesionComo(1);

        assertTrue(servicio.cambiarEstado(3, false));
        verify(dao).cambiarEstado(3, false);
    }

    @Test
    @DisplayName("No se puede quitar el rol al último administrador activo")
    void noQuitaRolAlUltimoAdministrador() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(2)).thenReturn(crearUsuario(2, "Administrador", true));
        when(dao.contarAdministradoresActivos()).thenReturn(1);
        UsuarioService servicio = new UsuarioService(dao);

        Usuario editado = crearUsuario(2, "Vendedor", true);

        assertFalse(servicio.actualizar(editado));
        verify(dao, never()).actualizar(any(Usuario.class));
    }

    @Test
    @DisplayName("Se puede cambiar el rol de un administrador si queda otro activo")
    void cambiaRolSiQuedaOtroAdministrador() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(2)).thenReturn(crearUsuario(2, "Administrador", true));
        when(dao.contarAdministradoresActivos()).thenReturn(2);
        UsuarioService servicio = new UsuarioService(dao);

        Usuario editado = crearUsuario(2, "Vendedor", true);
        when(dao.actualizar(editado)).thenReturn(true);

        assertTrue(servicio.actualizar(editado));
        verify(dao).actualizar(editado);
    }

    @Test
    @DisplayName("El último administrador puede editar sus datos si conserva el rol")
    void ultimoAdministradorPuedeEditarDatos() {
        UsuarioDAO dao = mock(UsuarioDAO.class);
        when(dao.buscarPorId(2)).thenReturn(crearUsuario(2, "Administrador", true));
        when(dao.contarAdministradoresActivos()).thenReturn(1);
        UsuarioService servicio = new UsuarioService(dao);

        Usuario editado = crearUsuario(2, "Administrador", true);
        when(dao.actualizar(editado)).thenReturn(true);

        assertTrue(servicio.actualizar(editado));
        verify(dao).actualizar(editado);
    }
}
