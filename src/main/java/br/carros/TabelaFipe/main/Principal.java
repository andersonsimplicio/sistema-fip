package br.carros.TabelaFipe.main;

import br.carros.TabelaFipe.model.CarroFipe;
import br.carros.TabelaFipe.servico.ConsumoApi;

import java.io.IOException;
import java.sql.SQLOutput;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import br.carros.TabelaFipe.servico.ConverteDados;
import br.carros.TabelaFipe.model.Dados;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private final String URL_BASE = "https://fipe.parallelum.com.br/api/v2/vehicleType/brands";
    private final String URL_BASE_MARCAS = "https://fipe.parallelum.com.br/api/v2/vehicleType/brands/brandId/models";
    private final String URL_BASE_ANOS = "https://fipe.parallelum.com.br/api/v2/vehicleType/brands/brandId/models/modelId/years";
    private final String URL_BASE_FIP = "https://fipe.parallelum.com.br/api/v2/vehicleType/brands/brandId/models/modelId/years/yearId";
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    public void exibeMenu() throws IOException {
        var menu = """
            *** OPÇÕES ***
            Carro
            Moto
            Caminhão
            
            Digite uma das opções para consulta:
            """;

        System.out.print(menu);
        var opcao = leitura.nextLine();
        String endereco="";

           if(opcao.toLowerCase().contains("carr")){
                opcao="cars";
                endereco = URL_BASE.replace("vehicleType","cars");
            }else {
               if (opcao.toLowerCase().contains("mot")) {
                   opcao="motorcycles";
                   endereco = URL_BASE.replace("vehicleType", "motorcycles");
               } else {
                   opcao="trucks";
                   endereco = URL_BASE.replace("vehicleType", "trucks");
               }
           }
        try {
            var json = consumo.obterDados(endereco);
            var marcas = conversor.obterlista(json,Dados.class);
            marcas.stream()
                    .sorted(Comparator.comparingInt(d -> Integer.parseInt(d.code())));
                    //.forEach(System.out::println);
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
        var menu_marcas = """
            *** CODIGO DO MODELO ***
           Digite uma das opções de marcas para consulta: """;
        System.out.print(menu_marcas);
        var codigo = leitura.nextLine();
        try {
            endereco = URL_BASE_MARCAS.replace("vehicleType",opcao).replace("brandId",codigo);
            var json = consumo.obterDados(endereco);
            var modelo = conversor.obterlista(json,Dados.class);
            modelo.stream()
                    .sorted(Comparator.comparing(Dados::name))
                    .forEach(System.out::println);
            System.out.println("Digite um modelo de carro para consulta:");
            var modelCar = leitura.nextLine();
            List<Dados> modelosFiltros = modelo.stream()
                    .filter(m -> m.name().toLowerCase().contains(modelCar.toLowerCase()))
                    .collect(Collectors.toList());
            System.out.println("_______________Lista de "+modelCar+" encontrados _______________");
            modelosFiltros.stream()
                    .sorted(Comparator.comparingInt(d -> Integer.parseInt(d.code())))
                    .forEach(System.out::println);

            System.out.println("_______________Digite o codigo de "+modelCar+" para obter anos de avaliação _______________");
            var codigoModelo = leitura.nextLine();
            endereco = URL_BASE_ANOS.replace("vehicleType",opcao).replace("brandId",codigo).replace("modelId",codigoModelo);
            json = consumo.obterDados(endereco);
            var modeloAnosAvaliacao = conversor.obterlista(json,Dados.class);
            System.out.println("----------------------Tipo: "+opcao +" Modelo "+modelCar+" Codigo: "+codigo+"-----------------------------------");
            modeloAnosAvaliacao.forEach(System.out::println);
            System.out.println("----------------------Digite o código do ano -----------------------------------\n COD:");
            var codigoAno = leitura.nextLine();
            var endereco_fip = URL_BASE_FIP.replace("vehicleType",opcao).replace("brandId",codigo).replace("modelId",codigoModelo).replace("yearId",codigoAno);
            System.out.println(endereco_fip);
            json = consumo.obterDados(endereco_fip);
            var veiculo =  conversor.obterDados(json, CarroFipe.class);
            System.out.println(veiculo.price());
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

    }
}
