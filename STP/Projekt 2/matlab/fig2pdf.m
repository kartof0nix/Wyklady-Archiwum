function fig2pdf(file, title_text, xl, yl)
    FOLDER = "../res/";
    xlabel(xl);
    ylabel(yl);
    title(title_text);
    
    legend show;
    grid on;
    
    set (0, 'DefaultLineLineWidth', 1.5)
    
    fig = gcf;
    ax = findall(fig, 'type', 'axes');
    
    % Backgrounds
    fig.Color = 'w';
    set(ax, 'Color', 'w');
    
    % Axes colors
    set(ax, 'XColor', 'k', 'YColor', 'k', 'ZColor', 'k');
    
    % All text → black
    set(findall(fig, 'Type', 'text'), 'Color', 'k');
    
    %set(findall(fig, 'Type', 'line'), 'Color', 'k');
    
    lgd = legend;   % or store handle when you create it
    lgd.Color = 'w';      % background
    lgd.TextColor = 'k';  % text
    lgd.EdgeColor = 'k';  % border
    lgd.Location = "southeast";  
    set(0 , 'defaulttextinterpreter' , 'latex');
    
    set (gca ,'fontsize' , 9)
    set ( gcf , 'Units' , 'centimeters' , 'Position' , [0 0 18 8])
    
    exportgraphics(fig, FOLDER + file, 'ContentType', 'vector')
    
    
    
    
    hold off;
end