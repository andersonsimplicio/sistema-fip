package br.carros.TabelaFipe.model;

import java.util.List;

public record CarroFipe(
        String brand,
        String codeFipe,
        String fuel,
        String fuelAcronym,
        String model,
        int modelYear,
        String price,
        List<HistoricoPreco> priceHistory,
        String referenceMonth,
        int vehicleType
)
{
}
