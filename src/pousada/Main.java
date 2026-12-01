package pousada;

import pousada.console.MenuPousada;

/**
 * Sistema de Gestão de Pousada — ponto de entrada.
 *
 *  Singleton  -> pousada.banco.BancoDeDados
 *  Builder    -> pousada.modelo.Reserva.Builder
 *  Decorator  -> pousada.tarifa.*            (estrutural)
 *  Observer   -> pousada.observer.* + ReservaServico (comportamental)
 *
 * Sem argumentos: abre o menu interativo (o usuário digita as operações).
 * Com o argumento "demo": roda o roteiro automático de demonstração.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            Demonstracao.executar();
        } else {
            new MenuPousada().iniciar();
        }
    }
}
