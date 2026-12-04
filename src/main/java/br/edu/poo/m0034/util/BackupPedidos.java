package br.edu.poo.m0034.util;

import br.edu.poo.m0034.model.Pedido;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class BackupPedidos {

    public static final String ARQUIVO = "backup_pedidos.ser";

    public static boolean existe() {
        return new File(ARQUIVO).exists();
    }

    // Grava a lista de pedidos no arquivo
    public static void exportar(List<Pedido> pedidos) throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {
            saida.writeObject(new ArrayList<>(pedidos));
        }
    }

    // Lê a lista de pedidos do arquivo
    @SuppressWarnings("unchecked")
    public static List<Pedido> importar() throws IOException, ClassNotFoundException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ARQUIVO))) {
            return (List<Pedido>) entrada.readObject();
        }
    }
}