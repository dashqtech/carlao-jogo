package nucleo;

import java.awt.CardLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Contrato central para a troca de telas. Cada módulo entrega um painel e a
 * integração decide quando ele deve ser exibido.
 */
public final class GerenciadorDeTelas {

    public enum Tela {
        MENU,
        MAPA,
        BATALHA,
        FIM
    }

    private final CardLayout layout = new CardLayout();
    private final JPanel container = new JPanel(layout);
    private final Map<Tela, JComponent> telas = new EnumMap<>(Tela.class);

    public JPanel getContainer() {
        return container;
    }

    public void registrar(Tela nome, JComponent componente) {
        if (telas.containsKey(nome)) {
            container.remove(telas.get(nome));
        }

        telas.put(nome, componente);
        container.add(componente, nome.name());
    }

    public void mostrar(Tela nome) {
        if (!telas.containsKey(nome)) {
            throw new IllegalStateException("Tela ainda não registrada: " + nome);
        }
        layout.show(container, nome.name());
    }
}
