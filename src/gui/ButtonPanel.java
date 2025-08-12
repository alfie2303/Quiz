package gui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * Panel mit drei konfigurierbaren Buttons, z.B. für typische Navigations- und
 * Aktionsknöpfe.
 */

public class ButtonPanel extends JPanel {
	/** Der erste Button (z.B. „Lösung anzeigen“ o.Ä.). */
	private final JButton btn1;
	/** Der zweite Button (z.B. „Antwort speichern“). */
	private final JButton btn2;
	/** Der dritte Button (z.B. „Nächste Frage“). */
	private final JButton btn3;

	/**
	 * Erstellt ein Panel mit drei Buttons.
	 */
	public ButtonPanel() {
		setPreferredSize(new Dimension(860, 50));
		setLayout(new BorderLayout());
		setBorder(null);

		JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
		leftPanel.setOpaque(false);
		btn1 = new JButton("Button 1");
		btn2 = new JButton("Button 2");
		leftPanel.add(btn1);
		leftPanel.add(Box.createHorizontalStrut(150));
		leftPanel.add(btn2);

		JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
		rightPanel.setOpaque(false);
		btn3 = new JButton("Button 3");
		rightPanel.add(btn3);

		add(leftPanel, BorderLayout.WEST);
		add(rightPanel, BorderLayout.EAST);
	}

	/**
	 * Beschriftet und registriert ActionListener für alle drei Buttons.
	 * 
	 * @param text1 Text für Button 1
	 * @param al1   Listener für Button 1
	 * @param text2 Text für Button 2
	 * @param al2   Listener für Button 2
	 * @param text3 Text für Button 3
	 * @param al3   Listener für Button 3
	 */
	public void configure(String text1, ActionListener al1, String text2, ActionListener al2, String text3,
			ActionListener al3) {
		setButton(btn1, text1, al1);
		setButton(btn2, text2, al2);
		setButton(btn3, text3, al3);
	}

	/**
	 * Setzt die Beschriftung und Listener eines Buttons.
	 * 
	 * @param btn    Zielbutton
	 * @param text   Beschriftung
	 * @param action ActionListener oder null
	 */
	private void setButton(JButton btn, String text, ActionListener action) {
		// Alte Listener entfernen
		for (ActionListener al : btn.getActionListeners())
			btn.removeActionListener(al);
		btn.setText(text);
		if (action != null)
			btn.addActionListener(action);
	}

	/** @return Button 1 */
	public JButton getBtn1() {
		return btn1;
	}

	/** @return Button 2 */
	public JButton getBtn2() {
		return btn2;
	}

	/** @return Button 3 */
	public JButton getBtn3() {
		return btn3;
	}
}
