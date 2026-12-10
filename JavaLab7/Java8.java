import java.awt.*;
import javax.swing.*;

public class Java8 extends JFrame {
    private static final String[] TEXT={"+20","Повтор хода","-50","Потеря очков","+30","+10","-10","Финиш!"};
    private static final int[] POINTS={20,0,-50,0,30,10,-10,0};
    private static final Color[] COLORS={new Color(160,250,160),new Color(255,250,190),new Color(255,155,155),new Color(255,100,130),new Color(90,240,90),new Color(200,255,200),new Color(255,205,205),new Color(70,210,130)};
    private final Java5.ThreeLabels[] cells=new Java5.ThreeLabels[8];
    private final Java6.Dice[] dice={new Java6.Dice(),new Java6.Dice()};
    private final JLabel[] scores={new JLabel("0",SwingConstants.CENTER),new JLabel("0",SwingConstants.CENTER)};
    private final int[] pos={-1,-1}, points={0,0};
    private final JLabel status=new JLabel("Ход игрока 1",SwingConstants.CENTER);
    private int turn=0;private boolean finished;
    public Java8(){
        super("Задание 8 — Игра с костями");setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel board=new JPanel(new GridLayout(3,3,3,3));
        for(int i=0;i<cells.length;i++){
            Java5.ThreeLabels cell=new Java5.ThreeLabels();cell.setPanelColor(COLORS[i]);cell.setCenterText(TEXT[i]);cell.setUpperText("");cell.setDownText("");cells[i]=cell;
        }
        JPanel center=new JPanel(new BorderLayout()); JPanel players=new JPanel(new GridLayout(1,2,6,6));
        for(int i=0;i<2;i++){
            final int player=i;JPanel p=new JPanel(new BorderLayout(2,2));p.add(new JLabel("Игрок "+(i+1),SwingConstants.CENTER),BorderLayout.NORTH);
            dice[i].setDotsColor(i==0?Color.RED:new Color(20,85,190));dice[i].setPreferredSize(new Dimension(75,75));p.add(dice[i],BorderLayout.CENTER);
            JPanel bottom=new JPanel(new BorderLayout());bottom.add(new JLabel("Очки",SwingConstants.CENTER),BorderLayout.NORTH);bottom.add(scores[i],BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);
            players.add(p);dice[i].addPropertyChangeListener("roll",e->movePlayer(player,(Integer)e.getNewValue()));
        }
        JButton restart=new JButton("Новая игра");restart.addActionListener(e->reset());center.add(players,BorderLayout.CENTER);center.add(restart,BorderLayout.SOUTH);

        board.add(cells[0]);board.add(cells[1]);board.add(cells[2]);
        board.add(cells[7]);board.add(center);board.add(cells[3]);
        board.add(cells[6]);board.add(cells[5]);board.add(cells[4]);
        add(board,BorderLayout.CENTER);add(status,BorderLayout.SOUTH);setSize(780,570);setMinimumSize(new Dimension(630,450));setLocationRelativeTo(null);reset();
    }
    private void reset(){
        finished=false;turn=0;for(int i=0;i<2;i++){pos[i]=-1;points[i]=0;dice[i].setDots(1);}update();status.setText("Ход игрока 1. Щелкните по его кости.");
    }
    private void update(){
        for(int i=0;i<cells.length;i++){cells[i].setUpperText(pos[0]==i?"Игрок 1":"");cells[i].setDownText(pos[1]==i?"Игрок 2":"");}
        for(int i=0;i<2;i++){scores[i].setText(String.valueOf(points[i]));dice[i].setActive(!finished&&i==turn);}
    }
    private void movePlayer(int player,int steps){
        if(finished||player!=turn)return;
        pos[player]=Math.min(cells.length-1,pos[player]+steps);int cell=pos[player];
        String action=TEXT[cell];
        if(cell==7){
            points[player]+=50;finished=true;update();
            String result=points[0]==points[1]?"Ничья!":"Победил игрок "+(points[0]>points[1]?1:2)+"!";
            status.setText(result);JOptionPane.showMessageDialog(this,result+"\nИгрок 1: "+points[0]+"\nИгрок 2: "+points[1],"Игра окончена",JOptionPane.INFORMATION_MESSAGE);return;
        }
        if(cell==3)points[player]=0;else points[player]+=POINTS[cell];
        if(cell!=1)turn=1-turn;
        update();status.setText("Игрок "+(player+1)+": выпало "+steps+", "+action+". Ход игрока "+(turn+1)+".");
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new Java8().setVisible(true));}
}
