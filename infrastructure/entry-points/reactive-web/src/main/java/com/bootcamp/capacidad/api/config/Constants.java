package com.bootcamp.capacidad.api.config;

public final class Constants {

    private Constants() {
    }

    public static final String CAPACIDADES_PATH = "/api/v1/capacidades";
    public static final String CAPACIDADES_EXISTENTES_PATH = CAPACIDADES_PATH + "/existentes";
    public static final String BOOTCAMP_CAPACIDADES_PATH = "/api/v1/bootcamps/{idBootcamp}/capacidades";
    public static final String BOOTCAMPS_CAPACIDADES_PATH = "/api/v1/bootcamps/capacidades";
    public static final String BOOTCAMPS_CAPACIDADES_ORDENADAS_PATH = BOOTCAMPS_CAPACIDADES_PATH + "/ordenadas";

    public static final String NOMBRE_OBLIGATORIO_MESSAGE = "El nombre de la capacidad es obligatorio";
    public static final String DESCRIPCION_OBLIGATORIA_MESSAGE = "La descripcion de la capacidad es obligatoria";
    public static final String TECNOLOGIAS_MINIMAS_MESSAGE = "La capacidad debe tener minimo 3 tecnologias";
    public static final String TECNOLOGIAS_MAXIMAS_MESSAGE = "La capacidad puede tener maximo 20 tecnologias";
    public static final String TECNOLOGIAS_REPETIDAS_MESSAGE = "La capacidad no puede tener tecnologias repetidas";
    public static final String TECNOLOGIA_NO_EXISTE_MESSAGE = "Una o mas tecnologias no existen";
    public static final String TECNOLOGIA_SERVICIO_NO_DISPONIBLE_MESSAGE = "El servicio de tecnologias no esta disponible, la capacidad no se registro";
    public static final String PAGINA_INVALIDA_MESSAGE = "page debe ser 0 o mayor y size debe ser 1 o mayor";
    public static final String CAMPO_ORDEN_INVALIDO_MESSAGE = "sortBy debe ser nombre o cantidadTecnologias";
    public static final String DIRECCION_INVALIDA_MESSAGE = "direction debe ser asc o desc";
    public static final String NO_AUTENTICADO_MESSAGE = "Token ausente, invalido o vencido";
    public static final String SIN_PERMISOS_MESSAGE = "No tiene permisos para esta operacion";
    public static final String CAPACIDADES_REQUERIDAS_MESSAGE = "La lista de capacidades es obligatoria";
    public static final String PETICION_INVALIDA_MESSAGE = "La peticion no es valida";
    public static final String ERROR_INTERNO_MESSAGE = "Error interno del servidor";
}
