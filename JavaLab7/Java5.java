import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.*;
import javax.swing.*;

public class Java5 {
    public static class ThreeLabels extends JPanel {
        private final JLabel upperLabel=new JLabel("Верхняя метка",SwingConstants.LEFT);
        private final JLabel downLabel=new JLabel("Нижняя метка",SwingConstants.RIGHT);
        private final JLabel centerLabel=new JLabel("Центральная метка",SwingConstants.CENTER);
        public ThreeLabels(){
            super(new BorderLayout());
            Font small=new Font("dialog",Font.BOLD|Font.ITALIC,10);
            upperLabel.setFont(small);downLabel.setFont(small);centerLabel.setFont(new Font("dialog",Font.BOLD,18));
            setBackground(new Color(210,235,210));setPreferredSize(new Dimension(250,140));
            setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
            add(upperLabel,BorderLayout.NORTH);add(downLabel,BorderLayout.SOUTH);add(centerLabel,BorderLayout.CENTER);
        }
        public String getUpperText(){return upperLabel.getText();}
        public void setUpperText(String s){String old=getUpperText();upperLabel.setText(s);firePropertyChange("upperText",old,s);}
        public String getDownText(){return downLabel.getText();}
        public void setDownText(String s){String old=getDownText();downLabel.setText(s);firePropertyChange("downText",old,s);}
        public String getCenterText(){return centerLabel.getText();}
        public void setCenterText(String s){String old=getCenterText();centerLabel.setText(s);firePropertyChange("centerText",old,s);}
        public Color getPanelColor(){return getBackground();}
        public void setPanelColor(Color c){Color old=getPanelColor();setBackground(c);firePropertyChange("panelColor",old,c);repaint();}
    }
    public static class ThreeLabelsBeanInfo extends SimpleBeanInfo {
        @Override public PropertyDescriptor[] getPropertyDescriptors(){
            try{
                String[] names={"upperText","downText","centerText","panelColor"};PropertyDescriptor[] p=new PropertyDescriptor[names.length];
                for(int i=0;i<names.length;i++){p[i]=new PropertyDescriptor(names[i],ThreeLabels.class);p[i].setBound(true);}
                return p;
            }catch(IntrospectionException e){throw new IllegalStateException(e);}
        }
        @Override public Image getIcon(int kind){
            if(kind!=ICON_COLOR_16x16&&kind!=ICON_COLOR_32x32)return null;
            int size=kind==ICON_COLOR_16x16?16:32;
            Image icon=loadImage("labels"+size+".gif"); if(icon!=null)return icon;
            BufferedImage im=new BufferedImage(size,size,BufferedImage.TYPE_INT_RGB);Graphics g=im.getGraphics();
            g.setColor(new Color(210,235,210));g.fillRect(0,0,size,size);g.setColor(Color.BLACK);g.drawRect(0,0,size-1,size-1);g.drawLine(2,3,size/2,3);g.drawLine(3,size/2,size-4,size/2);g.drawLine(size/2,size-4,size-3,size-4);g.dispose();return im;
        }
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        JFrame f=new JFrame("Задание 5 — Панель с метками");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ThreeLabels bean=new ThreeLabels(); f.add(bean,BorderLayout.CENTER);
        JPanel tools=new JPanel(new GridLayout(0,2,5,5));
        JTextField up=new JTextField(bean.getUpperText()), mid=new JTextField(bean.getCenterText()), down=new JTextField(bean.getDownText());
        tools.add(new JLabel("Верхняя метка:"));tools.add(up);tools.add(new JLabel("Центральная метка:"));tools.add(mid);tools.add(new JLabel("Нижняя метка:"));tools.add(down);
        JButton apply=new JButton("Применить"), color=new JButton("Цвет фона");tools.add(apply);tools.add(color);
        apply.addActionListener(e->{bean.setUpperText(up.getText());bean.setCenterText(mid.getText());bean.setDownText(down.getText());});
        color.addActionListener(e->{Color c=JColorChooser.showDialog(f,"Фон",bean.getPanelColor());if(c!=null)bean.setPanelColor(c);});
        f.add(tools,BorderLayout.SOUTH);f.setSize(450,300);f.setLocationRelativeTo(null);f.setVisible(true);
    });}
}
