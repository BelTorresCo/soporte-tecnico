"""
Oraculo independiente - Pregunta 01.

Recalcula, sin reutilizar codigo Java, el total esperado de las 120 combinaciones validas
(2 tipos x 10 cantidades x 3 prioridades x 2 tipos de cliente) aplicando las reglas
del enunciado al pie de la letra. Genera el CSV que usa la prueba parametrizada E12.

Uso:  python3 herramientas/oraculo_pregunta01.py
"""
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

TARIFA = {"SOFTWARE": Decimal("60"), "HARDWARE": Decimal("100")}
RECARGO = {"NORMAL": Decimal("0"), "URGENTE": Decimal("30"), "CRITICA": Decimal("70")}
DESCUENTO_CORPORATIVO = Decimal("0.05")


def porcentaje_volumen(equipos: int) -> Decimal:
    if 1 <= equipos <= 2:
        return Decimal("0")
    if 3 <= equipos <= 5:
        return Decimal("0.10")
    if 6 <= equipos <= 10:
        return Decimal("0.15")
    raise ValueError("cantidad fuera de rango")


def total(tipo: str, equipos: int, prioridad: str, cliente: str) -> Decimal:
    tarifa_equipos = TARIFA[tipo] * equipos
    tras_volumen = tarifa_equipos * (1 - porcentaje_volumen(equipos))
    tras_corporativo = tras_volumen * (1 - DESCUENTO_CORPORATIVO) if cliente == "CORPORATIVO" else tras_volumen
    con_urgencia = tras_corporativo + RECARGO[prioridad]
    return con_urgencia.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)


def main() -> None:
    destino = Path(__file__).resolve().parent.parent / "src/test/resources/pregunta01/casos_esperados.csv"
    destino.parent.mkdir(parents=True, exist_ok=True)
    filas = ["tipo,equipos,prioridad,cliente,total"]
    for tipo in TARIFA:
        for equipos in range(1, 11):
            for prioridad in RECARGO:
                for cliente in ("REGULAR", "CORPORATIVO"):
                    filas.append(f"{tipo},{equipos},{prioridad},{cliente},{total(tipo, equipos, prioridad, cliente)}")
    destino.write_text("\n".join(filas) + "\n", encoding="utf-8")
    print(f"{len(filas) - 1} casos escritos en {destino}")


if __name__ == "__main__":
    main()
