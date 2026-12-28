package logic;

public class Wire
{
    private Pin x;
    private Pin y;

    public Wire(Pin start, Pin end){

        if(ConnectionValidator.canConnect(start,end)){
            this.x = start;
            this.y = end;
        }
        else{
            throw new IllegalArgumentException("Cannot connect");
        }

        this.x = start;
        this.y = end;
    }

    public Pin getX() {return this.x;}
    public Pin getY() {return this.y;}
}
