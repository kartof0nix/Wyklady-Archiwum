function M = StoMp(s,N)
%UNTITLED6 Summary of this function goes here
%   Detailed explanation goes here
arguments (Input)
    s (1, :) double
    N int32
end

arguments (Output)
    M(:,:) double
end
D = length(s);

M = zeros(N, D-1);
s = [s, ones(1, N) * s(end)];
for i = 1:D-1
    M(:,i)=   (s(i+1:i+N) - ones(1, N)*s(i))';
end


end