import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class A{
    
    public static void main(String[] args) {
        
        Scanner in = new Scanner(System.in);
        
        int t = in.nextInt();
        while(t-- > 0){
            
            List<Long> a = new ArrayList<Long>();
            int n = in.nextInt();

            for(long i = 1; i <= n; i++){
                a.add(in.nextLong());
            }
            long res = 0;
            for(int i = n-1; i >= 1; i--){
                if(a.get(i) > 0){
                    a.set(i-1, a.get(i-1) + a.get(i));
                    res += 1;
                }
            }
            res += (a.get(0)) > 0 ? 1 : 0;


            System.out.println(res);
        }
        in.close();
    }
}