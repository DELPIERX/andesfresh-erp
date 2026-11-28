/* Filtro instantáneo de tablas: <input data-filtro-tabla="#tabla" data-filtro-aviso="#aviso"> */
(function () {
    'use strict';

    function normalizar(texto) {
        return (texto || '').toString().toLowerCase()
            .normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    document.querySelectorAll('input[data-filtro-tabla]').forEach(function (input) {
        var tabla = document.querySelector(input.getAttribute('data-filtro-tabla'));
        if (!tabla || !tabla.tBodies.length) { return; }
        var aviso = document.querySelector(input.getAttribute('data-filtro-aviso'));
        var filas = Array.prototype.slice.call(tabla.tBodies[0].rows).filter(function (fila) {
            return !fila.hasAttribute('data-sin-datos');
        });
        var textos = filas.map(function (fila) { return normalizar(fila.textContent); });

        function filtrar() {
            var palabras = normalizar(input.value).trim().split(/\s+/).filter(Boolean);
            var visibles = 0;
            filas.forEach(function (fila, i) {
                var coincide = palabras.every(function (p) { return textos[i].indexOf(p) !== -1; });
                fila.hidden = !coincide;
                if (coincide) { visibles++; }
            });
            if (aviso) { aviso.hidden = !(filas.length > 0 && visibles === 0); }
        }

        input.addEventListener('input', filtrar);
        input.addEventListener('search', filtrar);
    });
})();
