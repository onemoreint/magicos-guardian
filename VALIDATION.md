# MagicOS Guardian 0.1.0 Preview 2 · José Lugo

[Compilación](https://github.com/onemoreint/magicos-guardian/actions/runs/49061109649) · [Firma, emulador y publicación](https://github.com/onemoreint/magicos-guardian/actions/runs/49061109650)

- El emulador Android 15 instaló la APK firmada y abrió el panel en inglés. Se observaron los estados de muestreo, cancelación y tarea pendiente. Tras cancelar la tarea volvió a aparecer el botón de programación. La prueba pulsó el borrado sin comprobar el almacenamiento después.
- La primera preview no mostró el control de cancelación durante la prueba automatizada. Usa la segunda. Para pasar de una a otra hay que conservar los resultados manualmente y desinstalar la primera debido a las firmas independientes.
- APK SHA-256 `84faeaade077192d20cb13f6a290b0b6df1ea1c433341109b1a2487f9e6a079d`
- Certificado SHA-256 `aedd63e8e05b5ecd43095c038857e3bb304cd0c1cdca10497211bd9510085db5`
- Firma v2 y v3. Los tres archivos públicos se compararon byte por byte con los originales.
- Siguen pendientes las mediciones completas con la pantalla bloqueada, la validación en un HONOR físico, los demás idiomas en pantalla, la accesibilidad y la firma estable. Ver [plan](TESTING.md) y [publicación estable](RELEASE.md).
