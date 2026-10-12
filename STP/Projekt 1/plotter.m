
% res = z6
%z3;
z6;

function z3
    
    sbM = [-1, -2, -4, -6];
    A = [-21/2 -29 21/2 90; 1 0 0 0; 0 1 0 0; 0 0 1 0];
    B = [1; 0; 0; 0];
    
    x0 = [-5 2 -3 3];
    
    x1_plots(1, 4) = timeseries("");
    x2_plots(1, 4) = timeseries("");
    x3_plots(1, 4) = timeseries("");
    x4_plots(1, 4) = timeseries("");
    u_plots(1, 4) = timeseries("");
    for i = 1:4
        sb = sbM(i);
        K = acker(A, B, [1 1 1 1] * sb);
    

        simIn = Simulink.SimulationInput('regulator');
        simIn = simIn.setVariable('K', K);
        simIn = simIn.setVariable('x0', x0);
        
        simOut = sim(simIn);
        figure
        hold on;
        
        x1_plots(i) = simOut.get('x1');
        x2_plots(i) = simOut.get('x2');
        x3_plots(i) = simOut.get('x3');
        x4_plots(i) = simOut.get('x4');
        u_plots(i) = simOut.get('u');

        %plot(results.Time, results.Data, "DisplayName", "Model zlinearyzowany");
        hold on;
        %fig2pdf("zad9_" + i + ".pdf", "Porównanie m. zlinearyzowanego i transmitancjii u_lin=" + u_lin, "t", "y(t)");
    end
    
    figure;
    hold on;
    for i = 1:4
        plot(x1_plots(i).Time, x1_plots(i).Data, "DisplayName", "Regulator s_b=" + sbM(i));
    end
    fig2pdf("zad3_x1" + ".pdf", "x1", "t", "x1(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x2_plots(i).Time, x2_plots(i).Data, "DisplayName", "Regulator s_b=" + sbM(i));
    end
    fig2pdf("zad3_x2" + ".pdf", "x2", "t", "x2(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x3_plots(i).Time, x3_plots(i).Data, "DisplayName", "Regulator s_b=" + sbM(i));
    end
    fig2pdf("zad3_x3" + ".pdf", "x3", "t", "x3(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x4_plots(i).Time, x4_plots(i).Data, "DisplayName", "Regulator s_b=" + sbM(i));
    end
    fig2pdf("zad3_x4" + ".pdf", "x4", "t", "x4(t)");


    figure;
    hold on;
    for i = 1:4
        plot(u_plots(i).Time, u_plots(i).Data, "DisplayName", "Regulator s_b=" + sbM(i));
    end
    fig2pdf("zad3_u" + ".pdf", "u", "t", "u(t)");


end


function z5
    
    s_oM = [-2, -4, -8, -14];
    A = [-21/2 -29 21/2 90; 1 0 0 0; 0 1 0 0; 0 0 1 0];
    B = [1; 0; 0; 0];
    C = [0 0 1 3/2];

    x0 = [-5 2 -3 3];
    x0_ = [0 0 0 0];
    
    x1_plots(1, 4) = timeseries("");
    x2_plots(1, 4) = timeseries("");
    x3_plots(1, 4) = timeseries("");
    x4_plots(1, 4) = timeseries("");
    
    for i = 1:4
        sb = -2;
        s_o = s_oM(i);

        K = acker(A, B, [1 1 1 1] * sb);
        L = acker(A', C', [s_o, s_o, s_o, s_o]);

        simIn = Simulink.SimulationInput('ocena_obserwatora');
        simIn = simIn.setVariable('K', K);
        simIn = simIn.setVariable('A', A);
        simIn = simIn.setVariable('B', B);
        simIn = simIn.setVariable('C', C);

        simIn = simIn.setVariable('L', L);
        simIn = simIn.setVariable('x0_', x0_);
        simIn = simIn.setVariable('x0', x0);
        
        simOut = sim(simIn);
        figure
        hold on;
        
        x1_plots(i) = simOut.get('x1');
        x2_plots(i) = simOut.get('x2');
        x3_plots(i) = simOut.get('x3');
        x4_plots(i) = simOut.get('x4');

        %plot(results.Time, results.Data, "DisplayName", "Model zlinearyzowany");
        hold on;
        J0 = 0;

        for xi=[x1_plots(i)  x2_plots(i)  x3_plots(i)  x4_plots(i)]
            J0 = J0 + trapz(xi.Time, xi.Data, 1);
        end;

        latex(str2sym("J_0("+s_o+") = " + J0))
        %fig2pdf("zad5_" + i + ".pdf", "Porównanie m. zlinearyzowanego i transmitancjii u_lin=" + u_lin, "t", "y(t)");
    end
    %return
    figure;
    hold on;
    for i = 1:4
        plot(x1_plots(i).Time, x1_plots(i).Data, "DisplayName", "Obserwator s_o=" + s_oM(i));
    end
    fig2pdf("zad5_x1" + ".pdf", "x1", "t", "x1(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x2_plots(i).Time, x2_plots(i).Data, "DisplayName", "Obserwator s_o=" + s_oM(i));
    end
    fig2pdf("zad5_x2" + ".pdf", "x2", "t", "x2(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x3_plots(i).Time, x3_plots(i).Data, "DisplayName", "Obserwator s_o=" + s_oM(i));
    end
    fig2pdf("zad5_x3" + ".pdf", "x3", "t", "x3(t)");

    figure;
    hold on;
    for i = 1:4
        plot(x4_plots(i).Time, x4_plots(i).Data, "DisplayName", "Obserwator s_o=" + s_oM(i));
    end
    fig2pdf("zad5_x4" + ".pdf", "x4", "t", "x4(t)");



end

function z6
    NAMES = ["Zerowy x_0 obserwatora", "Niezerowy x_0 obserwatora"];
    s_oM = [-8, -8];
    Q = 2;

    A = [-21/2 -29 21/2 90; 1 0 0 0; 0 1 0 0; 0 0 1 0];
    B = [1; 0; 0; 0];
    C = [0 0 1 3/2];

    x0 = [-5 2 -3 3];
    x0_ = [0 0 0 0];
    
    x1_plots(1, 4) = timeseries("");
    x2_plots(1, 4) = timeseries("");
    x3_plots(1, 4) = timeseries("");
    x4_plots(1, 4) = timeseries("");
    u_plots(1, 4) = timeseries("");
    for i = 1:Q
        sb = -2;
        s_o = s_oM(i);

        K = acker(A, B, [1 1 1 1] * sb);
        L = acker(A', C', [s_o, s_o, s_o, s_o]);

        simIn = Simulink.SimulationInput('regulator_obserwator');
        simIn = simIn.setVariable('K', K);
        simIn = simIn.setVariable('A', A);
        simIn = simIn.setVariable('B', B);
        simIn = simIn.setVariable('C', C);

        simIn = simIn.setVariable('L', L);
        simIn = simIn.setVariable('x0_', x0_);
        simIn = simIn.setVariable('x0', x0);
        
        simOut = sim(simIn);
        figure
        hold on;
        
        x1_plots(i) = simOut.get('x1');
        x2_plots(i) = simOut.get('x2');
        x3_plots(i) = simOut.get('x3');
        x4_plots(i) = simOut.get('x4');
        u_plots(i) =  simOut.get('u');;
        x0_ = [-10 10 -20 20];

    end

    %return
    figure;

    hold on;
    for i = 1:Q
        plot(x1_plots(i).Time, x1_plots(i).Data, "DisplayName", NAMES(i));
    end
    fig2pdf("zad6_x1" + ".pdf", "x1", "t", "x1(t)");

    figure;
    hold on;
    for i = 1:Q
        plot(x2_plots(i).Time, x2_plots(i).Data, "DisplayName", NAMES(i));
    end
    fig2pdf("zad6_x2" + ".pdf", "x2", "t", "x2(t)");

    figure;
    hold on;
    for i = 1:Q
        plot(x3_plots(i).Time, x3_plots(i).Data, "DisplayName", NAMES(i));
    end
    fig2pdf("zad6_x3" + ".pdf", "x3", "t", "x3(t)");

    figure;
    hold on;
    for i = 1:Q
        plot(x4_plots(i).Time, x4_plots(i).Data, "DisplayName", NAMES(i));
    end
    fig2pdf("zad6_x4" + ".pdf", "x4", "t", "x4(t)");

    figure;
    hold on;
    for i = 1:Q
        plot(u_plots(i).Time, u_plots(i).Data, "DisplayName",NAMES(i));
    end
    fig2pdf("zad6_u" + ".pdf", "u", "t", "u(t)");


end