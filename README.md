## Sistema de Reserva de Hoteles

Este ejemplo de juguete representa un sistema de reservas hoteleras:

- El sistema dispone de un catálogo de hoteles y un sistema de cuentas de usuario.
- Puede consultarse la disponibilidad para unas fechas dadas de un hotel concreto
o consultar todos los hoteles de una localidad.
- Finalmente un cliente puede hacer una reserva en el hotel seleccionado.

### Modelo

Hay algunos aspectos de la implementación que son particulares de mis preferencias
de programación y por tanto no es necesario imitar:

- Prefiero usar getter/setters al estilo fluent que el tradicional:

    `clase.getPropiedad() -> clase.propiedad()`
    
    `clase.setPropiedad(valor) -> clase.propiedad(valor)`
    
- Uso la clase Optional para evitar usar valores nulos en las devoluciones de 
las operaciones (p. ej. el login si no encuentra el cliente o la clave es incorrecta).