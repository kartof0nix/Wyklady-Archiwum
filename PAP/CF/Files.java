import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.Stack;

public class Files{
    
    public static void main(String[] args) {
        InputStreamReader in = null;
        // OutputStreamWriter out = null;
        try{
            try {
                in = new InputStreamReader(new FileInputStream("./input.txt"));
                // out = new OutputStreamWriter(new FileOutputStream("output.txt"));
                char c[] = new char[1024];
                in.read(c);
                Stack<Integer> s = new Stack<Integer>();
                List<String> keys;

                for(int i = 0; i < c.length - 4; i++){
                    if(c[i] == ':' && c[i+1] == '/' && c[i+2] == '/'){
                        s.add(i+3);
                    }
                    if(c[i] == '@' && s.size() > 0){
                        var r = String.valueOf(Arrays.copyOfRange(c, s.getLast(), i));
                        s.removeLast();
                        System.out.println("Found key '" + r +"'");

                    }
                }
            } finally {
                if(in != null){
                    in.close();;
                }
            }
        }
        catch( Exception e){
            System.out.println("Failed with " + e);
        }
        // Scanner in = new Scanner(System.in);
        
        // int t = in.nextInt();
        // while(t-- > 0){
            
        //     List<Long> a = new ArrayList<Long>();
        //     int n = in.nextInt();

        //     for(long i = 1; i <= n; i++){
        //         a.add(in.nextLong());
        //     }
        //     long res = 0;
        //     for(int i = n-1; i >= 1; i--){
        //         if(a.get(i) > 0){
        //             a.set(i-1, a.get(i-1) + a.get(i));
        //             res += 1;
        //         }
        //     }
        //     res += (a.get(0)) > 0 ? 1 : 0;


        //     System.out.println(res);
        // }
        // in.close();
    }
}