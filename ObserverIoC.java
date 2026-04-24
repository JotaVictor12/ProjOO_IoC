import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// interface que define os métodos que devem ser implementados pelo Observer.
interface Observer {
    void update(Subject subject, String parametro, double valorAntigo, double valorNovo);
}

// interface que define os métodos que devem ser implementados pelo Subject.
interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(String parametro, double valorAntigo, double valorNovo);
    String getNome();
}

// Classe que implementa a interface Observer. 
class Instituicao implements Observer {
    private final String nome;

// Construtor da classe Instituicao.
    public Instituicao(String nome) {
        this.nome = nome;
    }

// implementa o método update da interface Observer.
    @Override
    public void update(Subject subject, String parametro, double valorAntigo, double valorNovo) {
        String unidade = obterUnidade(parametro);
        
        System.out.printf("[%s] Notificação recebida: %s do %s alterada %s%s -> %s%s%n",
                this.nome,
                parametro,
                subject.getNome(),
                formatarValor(valorAntigo), unidade,
                formatarValor(valorNovo), unidade);
    }

// Método utilizado pelo método update. 
    private String obterUnidade(String parametro) {
        if (parametro.equalsIgnoreCase("Temperatura")) {
            return "°C";
        }
        return ""; 
    }
// Método utilizado pelo método update. 
    private String formatarValor(double valor) {
        if (valor == (long) valor) {
            return String.format("%d", (long) valor);
        } else {
            return String.valueOf(valor);
        }
    }
}

// Classe que implementa a interface Subject.
class Rio implements Subject {
    private final String nome;
    private final List<Observer> observadores;
    private double temperatura;
    private double ph;
    private double pressao;
    private double umidade;

// Construtor da classe Subject.
    public Rio(String nome, double tempInicial, double phInicial, double pressaoInicial, double umidadeInicial) {
        this.nome = nome;
        this.observadores = new ArrayList<>();
        this.temperatura = tempInicial;
        this.ph = phInicial;
        this.pressao = pressaoInicial;
        this.umidade = umidadeInicial;
    }

// implementa o método addObserver da interface Subject.
    @Override
    public void addObserver(Observer observer) {
        if (!observadores.contains(observer)) {
            observadores.add(observer);
        }
    }

// implementa o método removeObserver da interface Subject.
    @Override
    public void removeObserver(Observer observer) {
        observadores.remove(observer);
    }
    
// implementa o método notifyObservers da interface Subject.
// Callback do nosso sujeito, onde ele chama o método update do observer. 
// O tipo do Callback pode ser definido como modelo Push.
    @Override
    public void notifyObservers(String parametro, double valorAntigo, double valorNovo) {
        for (Observer obs : observadores) {
            obs.update(this, parametro, valorAntigo, valorNovo);
        }
    }

// Método utilizado pelo método update.
    @Override
    public String getNome() {
        return this.nome;
    }

// Método que simula o comportamento dos sensores. Recebe os valores e notifica caso haja alguma alteração.
    public void atualizarParametros(double novaTemp, double novoPh, double novaPressao, double novaUmidade) {
        if (this.temperatura != novaTemp) {
            double valorAntigo = this.temperatura;
            this.temperatura = novaTemp;
            notifyObservers("Temperatura", valorAntigo, novaTemp);
        }
        if (this.ph != novoPh) {
            double valorAntigo = this.ph;
            this.ph = novoPh;
            notifyObservers("Ph", valorAntigo, novoPh); 
        }
        if (this.pressao != novaPressao) {
            double valorAntigo = this.pressao;
            this.pressao = novaPressao;
            notifyObservers("Pressão", valorAntigo, novaPressao);
        }
        if (this.umidade != novaUmidade) {
            double valorAntigo = this.umidade;
            this.umidade = novaUmidade;
            notifyObservers("Umidade", valorAntigo, novaUmidade);
        }
    }
}

public class Main {
    public static void main(String[] args) {
        
        // Istanciando as instituições (Observadores).
        Observer inst1 = new Instituicao("Instituição 1");
        Observer inst2 = new Instituicao("Instituição 2");
        Observer inst3 = new Instituicao("Instituição 3");

        // Istanciando os PCDs (Sujeitos) com valores iniciais.
        Map<Integer, Rio> pcds = new HashMap<>();
        pcds.put(1, new Rio("Rio 1", 26, 6, 1, 50));
        pcds.put(2, new Rio("Rio 2", 25, 7, 1, 55));
        pcds.put(3, new Rio("Rio 3", 24, 6.5, 1, 60));
        pcds.put(4, new Rio("Rio 4", 27, 7.2, 1, 45));
        pcds.put(5, new Rio("Rio 5", 22, 6.8, 1, 50));

        // Mapeamento de inscrições: Quais instituições observam quais rios.
        // Inversão de controle: Relação Observer/Subject declarado em uma classe terceira (Main).
        
            // Observer 1 observa Subjects 1, 3 e 5.
            pcds.get(1).addObserver(inst1);
            pcds.get(3).addObserver(inst1);
            pcds.get(5).addObserver(inst1);
            
            // Observer 2 observa Subjects 1, 2 e 3.
            pcds.get(1).addObserver(inst2);
            pcds.get(2).addObserver(inst2);
            pcds.get(3).addObserver(inst2);
            
            // Observer 3 observa Subjects 2, 4 e 5.
            pcds.get(2).addObserver(inst3);
            pcds.get(4).addObserver(inst3);
            pcds.get(5).addObserver(inst3);

        // Inicialização do scanner. Permite que o usuário interaja com o sistema.
        Scanner scanner = new Scanner(System.in);
        boolean executando = true;

        System.out.println("=== Sistema de Monitoramento de PCDs ===");

        // Loop de interação.
        while (executando) {
            System.out.println("\n------------------------------------------------");
            System.out.println("Selecione o PCD (Rio) para atualizar os dados:");
            System.out.println("1 - Rio 1");
            System.out.println("2 - Rio 2");
            System.out.println("3 - Rio 3");
            System.out.println("4 - Rio 4");
            System.out.println("5 - Rio 5");
            System.out.println("0 - Sair do Sistema");
            System.out.print("Opção: ");

            int opcao = scanner.nextInt();

            if (opcao == 0) {
                executando = false;
                System.out.println("Encerrando o sistema de monitoramento...");
                continue;
            }

            // Valida se o rio escolhido existe.
            if (!pcds.containsKey(opcao)) {
                System.out.println("Opção inválida. Selecione um Rio de 1 a 5.");
                continue;
            }

            Rio rioEscolhido = pcds.get(opcao);

            System.out.println("\nDigite os novos parâmetros para o " + rioEscolhido.getNome() + " (Temperatura, pH, Pressão, Umidade):");
            System.out.print("Valores: ");
            
            // Leitura dos 4 parâmetros digitados.
            double novaTemp = scanner.nextDouble();
            double novoPh = scanner.nextDouble();
            double novaPressao = scanner.nextDouble();
            double novaUmidade = scanner.nextDouble();

            System.out.println("\n[Sistema] Processando dados...");
            
            // Passagem de dados para os Sujeitos.
            // Utiliza o método de atualizarParametros do Subject para iniciar a simulação do sistema
            rioEscolhido.atualizarParametros(novaTemp, novoPh, novaPressao, novaUmidade);
            
            System.out.println("[Sistema] Atualização concluída.");
        }

        // Finalização do scanner.
        scanner.close();
    }
}
