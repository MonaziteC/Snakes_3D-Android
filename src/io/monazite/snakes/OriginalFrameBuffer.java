package io.monazite.snakes;
/** S60 RGB444 tables and pre-draw buffer modes, from ddec..df88 and 229bc..22b38.
 * Pixels are original 0x00R0G0B0 words, with each nibble at bits 20/12/4.
 * This is not an Android ARGB blend or a postprocessing fade.
 */
public final class OriginalFrameBuffer {
    private OriginalFrameBuffer() {}
    public static int multiply444(int rgb,int factor){
        if(factor<0||factor>15)throw new IllegalArgumentException();
        int q=(factor<<12)/15;
        return (((rgb>>>8&15)*q>>12)<<8)|(((rgb>>>4&15)*q>>12)<<4)|((rgb&15)*q>>12);
    }
    public static int add444(int rgb,int amount){
        if(amount<0||amount>15)throw new IllegalArgumentException();
        return (Math.min(15,(rgb>>>8&15)+amount)<<8)|(Math.min(15,(rgb>>>4&15)+amount)<<4)|Math.min(15,(rgb&15)+amount);
    }
    public static int unpack444(int word){return ((word>>>12)&0xf00)|((word>>>8)&0xf0)|((word>>>4)&15);}
    public static int pack444(int rgb){return ((rgb&0xf00)<<12)|((rgb&0xf0)<<8)|((rgb&15)<<4);}
    /** Apply before drawing the next frame. byteCount is original framebuffer byte length.
     * Mode 1 black clear uses blocks of 32 bytes, as in the original; white clear uses all bytes.
     * Only the recovered modes 0–3 are exposed. No interpolation of table factor.
     */
    public static void beforeDraw(int[] words,int byteCount,int mode,boolean whiteClear){
        if(byteCount<0||(byteCount&3)!=0||byteCount/4>words.length)throw new IllegalArgumentException();
        int n=byteCount/4;
        switch(mode){
            case 0:return;
            case 1:java.util.Arrays.fill(words,0,whiteClear?n:(n&~7),whiteClear?-1:0);return;
            case 2:case 3:for(int i=0;i<n;i++){int c=unpack444(words[i]);words[i]=pack444(mode==2?multiply444(c,14):add444(c,1));}return;
            default:throw new IllegalArgumentException("unrecovered framebuffer mode");
        }
    }
}
