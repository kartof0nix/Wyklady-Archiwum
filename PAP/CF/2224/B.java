import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class B{
    
    public static void main(String[] args) {
        
        Scanner in = new Scanner(System.in);
        
        int t = in.nextInt();
        while(t-->0){

            
            List<Integer> a = new ArrayList<Integer>();
            int n = in.nextInt();
            for(int i = 0; i < n; i++){
                a.add(in.nextInt());
            }
            a.sort((s1, s2) -> Integer.compare(s2, s1));

            a.subList(1, a.size()).sort((s1, s2) -> Long.compare(s1, s2));
            // for(int i = 0; i < a.size(); i++){
            //     System.err.print(a.get(i));
            // }
            // System.err.println();
            ArrayList<Boolean> egg = new ArrayList<Boolean>(Collections.nCopies(n+4, Boolean.FALSE));

            int mex = 0;
            long res = 0;
            long max = 0;

            for(int i = 0; i < n; i++){
                // System.out.println(egg.size());
                if(a.get(i) <= n+1)
                    egg.set(a.get(i), Boolean.TRUE);

                while(egg.get(mex)){
                    mex += 1;
                }
                max = Long.max(max, a.get(i));

                res += max + mex;
            }


            System.out.println(res);
        }
        in.close();
    }
}