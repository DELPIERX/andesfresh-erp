/*
 * Formulario maestro-detalle de pedidos.
 * - Agregar fila: clona la primera fila y limpia sus valores.
 * - Quitar fila: siempre queda al menos una (si es la única, solo se limpia).
 * - Reindexar: renombra name/id a detalles[0].producto, detalles[1].producto, ...
 *   para que Spring enlace la List<DetallePedido> del Pedido.
 */
(function () {
    'use strict';

    var cuerpo = document.getElementById('detalles-cuerpo');
    var botonAgregar = document.getElementById('btn-agregar');
    if (!cuerpo || !botonAgregar) {
        return;
    }

    function filas() {
        return cuerpo.querySelectorAll('tr.fila-detalle');
    }

    function limpiar(fila) {
        fila.querySelectorAll('input').forEach(function (campo) {
            campo.value = '';
            campo.classList.remove('is-invalid');
        });
    }

    function reindexar() {
        filas().forEach(function (fila, i) {
            fila.querySelectorAll('input, select, textarea').forEach(function (campo) {
                if (campo.name) {
                    campo.name = campo.name.replace(/detalles\[\d+\]/, 'detalles[' + i + ']');
                }
                if (campo.id) {
                    // Thymeleaf genera ids del tipo "detalles0.producto"; se admite también "detalles[0].producto"
                    campo.id = campo.id.replace(/detalles\[?\d+\]?/, 'detalles' + i);
                }
            });
            var numero = fila.querySelector('.num-fila');
            if (numero) {
                numero.textContent = String(i + 1);
            }
        });
    }

    botonAgregar.addEventListener('click', function () {
        var nueva = filas()[0].cloneNode(true);
        limpiar(nueva);
        cuerpo.appendChild(nueva);
        reindexar();
        var primerCampo = nueva.querySelector('input');
        if (primerCampo) {
            primerCampo.focus();
        }
    });

    cuerpo.addEventListener('click', function (evento) {
        var boton = evento.target.closest('.btn-quitar');
        if (!boton) {
            return;
        }
        var fila = boton.closest('tr.fila-detalle');
        if (filas().length > 1) {
            fila.remove();
        } else {
            limpiar(fila); // siempre queda 1 fila
        }
        reindexar();
    });

    reindexar();
})();
