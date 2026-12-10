import java.awt.*;
import java.beans.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Java7 {
    private static JPanel inspect(Object bean) throws IntrospectionException {
        BeanInfo info=Introspector.getBeanInfo(bean.getClass());
        JPanel panel=new JPanel(new BorderLayout(5,5));
        JLabel title=new JLabel(bean.getClass().getSimpleName(),new ImageIcon(info.getIcon(BeanInfo.ICON_COLOR_32x32)),SwingConstants.LEFT);
        panel.add(title,BorderLayout.NORTH);panel.add((Component)bean,BorderLayout.CENTER);
        DefaultTableModel model=new DefaultTableModel(new String[]{"Свойство","Тип","Значение"},0){@Override public boolean isCellEditable(int r,int c){return c==2;}};
        PropertyDescriptor[] props=info.getPropertyDescriptors();
        for(PropertyDescriptor p:props){try{Object value=p.getReadMethod().invoke(bean);model.addRow(new Object[]{p.getName(),p.getPropertyType().getSimpleName(),format(value)});}catch(Exception e){throw new IllegalStateException(e);}}
        JTable table=new JTable(model);JScrollPane scroll=new JScrollPane(table);scroll.setPreferredSize(new Dimension(330,110));panel.add(scroll,BorderLayout.SOUTH);
        final boolean[] updating={false};
        model.addTableModelListener(e->{
            if(updating[0]||e.getColumn()!=2||e.getFirstRow()<0||e.getFirstRow()>=props.length)return;
            int r=e.getFirstRow();PropertyDescriptor p=props[r];
            try{
                String text=String.valueOf(model.getValueAt(r,2));Object value=text;Class<?> type=p.getPropertyType();
                if(type==int.class)value=Integer.parseInt(text);
                if(type==boolean.class){if(!text.equalsIgnoreCase("true")&&!text.equalsIgnoreCase("false"))throw new IllegalArgumentException("true / false");value=Boolean.parseBoolean(text);}
                if(type==Color.class)value=Color.decode(text);
                p.getWriteMethod().invoke(bean,value);
            }catch(Exception ex){JOptionPane.showMessageDialog(panel,"Некорректное значение. Цвет: #RRGGBB, число: 1–6.");}
            refresh(bean,props,model,updating);
        });
        ((Component)bean).addPropertyChangeListener(e->{for(PropertyDescriptor p:props)if(p.getName().equals(e.getPropertyName())){refresh(bean,props,model,updating);break;}});
        return panel;
    }
    private static String format(Object value){return value instanceof Color?String.format("#%06X",((Color)value).getRGB()&0xFFFFFF):String.valueOf(value);}
    private static void refresh(Object bean,PropertyDescriptor[] props,DefaultTableModel model,boolean[] updating){
        updating[0]=true;try{for(int i=0;i<props.length;i++)model.setValueAt(format(props[i].getReadMethod().invoke(bean)),i,2);}catch(Exception ex){throw new IllegalStateException(ex);}finally{updating[0]=false;}
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->{
        try{
            JFrame f=new JFrame("Задание 7 — Интроспекция JavaBeans");f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLayout(new GridLayout(1,2,10,10));f.add(inspect(new Java5.ThreeLabels()));f.add(inspect(new Java6.Dice()));f.setSize(760,360);f.setLocationRelativeTo(null);f.setVisible(true);
        }catch(IntrospectionException e){throw new IllegalStateException(e);}
    });}
}
