/*
 * ALUNO: Hendrick Gomes Gonçalves
 * PROJETO: Sistema de Gestão de Biblioteca Universitária - TP1
 */

import java.util.Scanner;

public class SistemaBibliotecaTP1 {

    public static void main(String[] args) {
        Scanner leitor = new Scanner(System.in);

        // Variáveis primitivas simulando um membro e um livro do acervo
        int emprestimosAtivosMembro = 2;
        int limiteMaximoEmprestimos = 3;
        int exemplaresDisponiveisLivro = 1;
        int exemplaresEmprestadosLivro = 2;
        int prazoPadraoDias = 14;
        double valorMultaPorDia = 2.50;
        boolean cadastroMembroValido = true;
        boolean exemplarBomEstado = true;

        int opcao;

        // Laço do-while: mantém o menu rodando até o usuário escolher 0 (Sair)
        do {
            System.out.println("\n==========================================");
            System.out.println("   SISTEMA DE BIBLIOTECA UNIVERSITARIA ");
            System.out.println("============================================");
            System.out.println("1 - Consultar status atual (Membro e Acervo)");
            System.out.println("2 - Realizar Emprestimo de Exemplar");
            System.out.println("3 - Realizar Devolucao e Calcular Multa");
            System.out.println("4 - Realizar Reserva de Livro");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opcao: ");

            opcao = leitor.nextInt();

            // Estrutura switch: direciona para a operação escolhida
            switch (opcao) {
                case 1:
                    System.out.println("\n--- Status Atual ---");
                    System.out.println("Cadastro do membro valido: " + cadastroMembroValido);
                    System.out.println(
                            "Emprestimos ativos do membro: " + emprestimosAtivosMembro + "/" + limiteMaximoEmprestimos);
                    System.out.println("Exemplares disponiveis na estante: " + exemplaresDisponiveisLivro);
                    System.out.println("Exemplares atualmente emprestados: " + exemplaresEmprestadosLivro);
                    System.out.println("Exemplar em bom estado: " + exemplarBomEstado);
                    break;

                case 2:
                    System.out.println("\n--- Processando Emprestimo ---");
                    if (!cadastroMembroValido) {
                        System.out.println("Bloqueado: o membro nao possui cadastro valido.");
                    } else if (emprestimosAtivosMembro >= limiteMaximoEmprestimos) {
                        System.out.println("Bloqueado: limite maximo de " + limiteMaximoEmprestimos
                                + " emprestimos ativos atingido.");
                    } else if (exemplaresDisponiveisLivro <= 0 || !exemplarBomEstado) {
                        System.out.println("Bloqueado: nao ha exemplar disponivel ou em condicoes adequadas de uso.");
                    } else {
                        emprestimosAtivosMembro++;
                        exemplaresDisponiveisLivro--;
                        exemplaresEmprestadosLivro++;
                        System.out.println("Emprestimo realizado com sucesso!");
                        System.out.println("Prazo de devolucao: " + prazoPadraoDias + " dias corridos.");
                    }
                    break;

                case 3:
                    System.out.println("\n--- Processando Devolucao ---");
                    if (emprestimosAtivosMembro <= 0) {
                        System.out.println("Aviso: o membro nao possui emprestimos ativos para devolver.");
                    } else {
                        System.out.print("Informe quantos dias corridos o exemplar ficou emprestado: ");
                        int diasDecorridos = leitor.nextInt();

                        if (diasDecorridos <= 0) {
                            System.out.println("Erro: a quantidade de dias deve ser maior que zero.");
                        } else {
                            emprestimosAtivosMembro--;
                            exemplaresDisponiveisLivro++;
                            exemplaresEmprestadosLivro--;

                            if (diasDecorridos > prazoPadraoDias) {
                                int diasAtraso = diasDecorridos - prazoPadraoDias;
                                double multaTotal = diasAtraso * valorMultaPorDia;
                                System.out.println("Devolucao concluida COM ATRASO de " + diasAtraso + " dias.");
                                System.out.printf("Multa gerada para o membro: R$ %.2f\n", multaTotal);
                            } else {
                                System.out.println("Devolucao concluida dentro do prazo (" + diasDecorridos
                                        + " dias). Sem multa.");
                            }
                        }
                    }
                    break;

                case 4:
                    System.out.println("\n--- Processando Reserva de Livro ---");
                    if (!cadastroMembroValido) {
                        System.out.println("Bloqueado: o membro precisa de cadastro valido para reservar.");
                    } else if (exemplaresDisponiveisLivro > 0) {
                        System.out.println(
                                "Reserva negada: ainda existe exemplar disponivel na estante. Faca o emprestimo diretamente.");
                    } else if (exemplaresEmprestadosLivro > 0) {
                        System.out.println(
                                "Reserva do livro registrada com sucesso! Voce entrou na fila de espera do titulo.");
                    } else {
                        System.out.println("Reserva indisponivel: nao ha exemplares deste livro em circulacao.");
                    }
                    break;

                case 0:
                    System.out.println("Encerrando o sistema...");
                    break;

                default:
                    System.out.println("Opcao invalida! Digite um numero de 0 a 4.");
                    break;
            }

        } while (opcao != 0);

        leitor.close();
    }
}