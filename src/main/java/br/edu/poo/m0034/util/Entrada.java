package br.edu.poo.m0034.util;

import java.math.BigDecimal;
import java.util.Scanner;

public class Entrada {

    // Um único Scanner para o programa todo
    private static final Scanner SC = new Scanner(System.in);

    public static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return SC.nextLine().trim();
    }

    // Se o usuário só apertar Enter, mantém o valor atual
    public static String lerTextoOpcional(String mensagem, String atual) {
        System.out.print(mensagem + " [" + atual + "]: ");
        String texto = SC.nextLine().trim();
        return texto.isEmpty() ? atual : texto;
    }

    public static int lerInt(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    public static int lerOpcao(String mensagem, int min, int max) {
        while (true) {
            int numero = lerInt(mensagem);
            if (numero >= min && numero <= max) {
                return numero;
            }
            System.out.println("Opção inválida. Escolha entre " + min + " e " + max + ".");
        }
    }

    public static BigDecimal lerDecimal(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem).replace(",", ".");
            try {
                return new BigDecimal(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex.: 25,90).");
            }
        }
    }

    public static BigDecimal lerDecimalOpcional(String mensagem, BigDecimal atual) {
        while (true) {
            System.out.print(mensagem + " [" + atual + "]: ");
            String texto = SC.nextLine().trim().replace(",", ".");
            if (texto.isEmpty()) {
                return atual;
            }
            try {
                return new BigDecimal(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex.: 25,90).");
            }
        }
    }

    public static boolean confirmar(String mensagem) {
        while (true) {
            String resposta = lerTexto(mensagem).toLowerCase();
            if (resposta.equals("s")) {
                return true;
            }
            if (resposta.equals("n")) {
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }
}