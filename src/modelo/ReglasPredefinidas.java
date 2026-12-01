package modelo;

/** Reglas de descuento listas para usar, escritas como expresiones lambda. */
public final class ReglasPredefinidas {

    private ReglasPredefinidas() {
    }

    /** Si el total es mayor a $10 aplica 15 % de descuento; si no, 0 %. */
    public static final ReglaDescuento DESCUENTO_MAYOR_A_10 =
            total -> total > 10 ? total * (1 - 0.15) : total;
}
