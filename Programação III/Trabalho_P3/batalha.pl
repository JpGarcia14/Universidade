:- use_module(library(random)).
:- use_module(library(lists)).
:- use_module(library(system)).

frota([
    barco(porta_avioes, 5, t_shape),
    barco(destroyer,    4, linear),
    barco(fragata,      3, linear),
    barco(fragata,      3, linear),
    barco(torpedeiro,   2, linear),
    barco(torpedeiro,   2, linear),
    barco(torpedeiro,   2, linear),
    barco(submarino,    1, linear)
]).

% Offsets (Base 0)
get_offsets(linear, Size, Rot, Coords) :-
    (Rot =:= 0 ; Rot =:= 2), !, 
    findall((0, C), (Limit is Size-1, between(0, Limit, C)), Coords).
get_offsets(linear, Size, _, Coords) :- 
    findall((R, 0), (Limit is Size-1, between(0, Limit, R)), Coords).

get_offsets(t_shape, _, 0, [(0,0), (0,-1), (0,1), (-1,0), (-2,0)]).
get_offsets(t_shape, _, 1, [(0,0), (-1,0), (1,0), (0,1), (0,2)]).
get_offsets(t_shape, _, 2, [(0,0), (0,-1), (0,1), (1,0), (2,0)]).
get_offsets(t_shape, _, 3, [(0,0), (-1,0), (1,0), (0,-1), (0,-2)]).


init_state(N, state(N, [], [], [])).

main(_Argv) :- main.

main :-
    % (Aviso 'Singleton' resolvido removendo current_input/1)
    current_output(Out), 
    set_stream(Out, buffer(false)), 
    prompt(_, ''), 
    init_state(8, S0), 
    catch(setup_phase(S0), Error, handle_error(Error)).

handle_error(Error) :-
    format(user_error, 'Erro detetado: ~w~n', [Error]),
    halt.

% Leitura Robusta
read_command(CmdList) :-
    read_line_to_string(user_input, String),
    process_input_string(String, CmdList).

process_input_string(end_of_file, _) :- halt.
process_input_string(String, CmdList) :-
    String \== end_of_file,
    split_string(String, " ", "\s\t\n\r", Parts),
    exclude(=(""), Parts, CleanParts), 
    (CleanParts = [] -> read_command(CmdList) ; maplist(atom_string_or_number, CleanParts, CmdList)).

atom_string_or_number(Str, Num) :- number_string(Num, Str), !.
atom_string_or_number(Str, Atom) :- atom_string(Atom, Str).


setup_phase(State) :-
    read_command(Cmd),
    process_setup(Cmd, State, NewState),
    (Cmd = ['vou', 'eu'] -> attack_phase(NewState);
     Cmd = ['vai', 'tu'] -> defend_phase(NewState);
     setup_phase(NewState)).

process_setup(['init', N], _, SNew) :- !, init_state(N, SNew).

% Random: Usa a lógica robusta (attempt_placement) para evitar loops infinitos
process_setup(['random'], state(N, _, H, T), state(N, Ships, H, T)) :- !,
    frota(Frota),
    place_ships_randomly(N, Frota, [], Ships).

% Manual: Ex: barco afonso 5 2 5 3 ...
process_setup(['barco', Nome | CoordsFlat], state(N, Ships, H, T), state(N, [NewShip|Ships], H, T)) :-
    parse_coords(CoordsFlat, CoordsParsed),
    NewShip = navio(Nome, CoordsParsed, CoordsParsed).

process_setup(_, S, S). 

parse_coords([], []).
parse_coords([R, C | Rest], [(R, C) | Pairs]) :-
    integer(R), integer(C),
    parse_coords(Rest, Pairs).
parse_coords(_, []). 


place_ships_randomly(N, Frota, _, FinalShips) :-
    between(1, 500, _), % Tenta até 500 vezes reiniciar o tabuleiro se falhar
    attempt_placement(N, Frota, [], FinalShips),
    !.

attempt_placement(_, [], Placed, Placed).
attempt_placement(N, [barco(Nome, Tam, Tipo)|Rest], CurrentShips, FinalShips) :-
    find_valid_spot(N, barco(Nome, Tam, Tipo), CurrentShips, NewShip),
    attempt_placement(N, Rest, [NewShip|CurrentShips], FinalShips).

find_valid_spot(N, barco(Nome, Tam, Tipo), ExistingShips, navio(Nome, ShipCoords, ShipCoords)) :-
    MaxIdx is N - 1,
    between(1, 100, _), % Tenta 100 posições locais antes de desistir e reiniciar
    random_between(0, MaxIdx, R),
    random_between(0, MaxIdx, C),
    random_between(0, 3, Rot),
    get_offsets(Tipo, Tam, Rot, Offsets),
    maplist(absolute_coord(R, C), Offsets, ShipCoords),
    valid_placement(N, ShipCoords, ExistingShips),
    !. 

absolute_coord(R, C, (OffR, OffC), (AbsR, AbsC)) :-
    AbsR is R + OffR, AbsC is C + OffC.

valid_placement(N, Coords, ExistingShips) :-
    MaxIdx is N - 1,
    forall(member((R,C), Coords), (R >= 0, R =< MaxIdx, C >= 0, C =< MaxIdx)),
    forall(member((R,C), Coords), \+ touches_any(R, C, ExistingShips)).

touches_any(R, C, ExistingShips) :-
    member(navio(_, ExistingCoords, _), ExistingShips),
    member((ExR, ExC), ExistingCoords),
    max_dist(R, C, ExR, ExC, D),
    D =< 1.

max_dist(R1, C1, R2, C2, Dist) :-
    DR is abs(R1 - R2), DC is abs(C1 - C2),
    Dist is max(DR, DC).


% --- Agente Ataca ---
attack_phase(state(N, MyShips, Hist, Targets)) :-
    choose_target(N, Hist, Targets, (R, C), NewTargets),
    format('tiro ~w ~w~n', [R, C]),
    read_command([ResType | Rest]),
    update_knowledge(N, ResType, Rest, (R, C), Hist, NewTargets, FinalHist, FinalTargets),
    (ResType == 'perdi' -> halt ; defend_phase(state(N, MyShips, FinalHist, FinalTargets))).

% --- Agente Defende ---
defend_phase(state(N, MyShips, Hist, Targets)) :-
    read_command(Cmd),
    (Cmd = ['tiro', R, C] ->
        process_incoming_shot(R, C, MyShips, NewMyShips, Reply),
        write_reply(Reply),
        (Reply == 'perdi' -> halt ; attack_phase(state(N, NewMyShips, Hist, Targets)))
    ;
        defend_phase(state(N, MyShips, Hist, Targets))
    ).

write_reply(agua) :- write('agua\n').
write_reply(tiro(Nome)) :- format('tiro ~w~n', [Nome]).
write_reply(afundado(Nome)) :- format('afundado ~w~n', [Nome]).
write_reply(perdi) :- write('perdi\n').


% Modo Alvo (Target): Usa a pilha de prioridade
choose_target(_, Hist, [(R,C)|Rest], (R,C), Rest) :-
    \+ member((R,C,_), Hist), !. 
choose_target(N, Hist, [_|Rest], Target, NewStack) :- 
    choose_target(N, Hist, Rest, Target, NewStack).

% Modo Caça (Hunt): Aleatório
choose_target(N, Hist, [], (R, C), []) :-
    repeat,
    MaxIdx is N - 1,
    random_between(0, MaxIdx, R),
    random_between(0, MaxIdx, C),
    \+ member((R, C, _), Hist),
    !.

% Atualizar Conhecimento
update_knowledge(_, 'agua', _, (R,C), Hist, Targets, [(R,C,agua)|Hist], Targets).
update_knowledge(_, 'afundado', _, (R,C), Hist, Targets, [(R,C,afundado)|Hist], Targets) :- true.
update_knowledge(_, 'perdi', _, (R,C), Hist, Targets, [(R,C,afundado)|Hist], Targets).

% TIRO -> Adicionar vizinhos válidos à pilha
update_knowledge(N, 'tiro', _, (R,C), Hist, Targets, [(R,C,tiro)|Hist], NewTargets) :-
    get_neighbors(R, C, Neighbors),
    MaxIdx is N - 1,
    % Filtra coordenadas fora do tabuleiro (evita o erro 'tiro 8 2' ou negativos)
    include(is_valid_coord(MaxIdx), Neighbors, ValidNeighbors),
    append(ValidNeighbors, Targets, NewTargets).

get_neighbors(R, C, [(R, C1), (R, C2), (R1, C), (R2, C)]) :-
    C1 is C - 1, C2 is C + 1, R1 is R - 1, R2 is R + 1.

is_valid_coord(Max, (R, C)) :-
    R >= 0, R =< Max,
    C >= 0, C =< Max.

process_incoming_shot(R, C, MyShips, NewShips, Response) :-
    (select(HitShip, MyShips, OtherShips), ship_hit(HitShip, R, C, NewHitShip))
    ->  NewShips = [NewHitShip | OtherShips],
        check_status(NewHitShip, MyShips, Response)
    ;   NewShips = MyShips,
        Response = agua.

ship_hit(navio(Nome, Vivas, Totais), R, C, navio(Nome, NovasVivas, Totais)) :-
    select((R,C), Vivas, NovasVivas).

check_status(navio(Nome, [], _), AllShips, FinalResponse) :-
    (all_ships_sunk(AllShips) -> FinalResponse = perdi ; FinalResponse = afundado(Nome)).
check_status(navio(Nome, _, _), _, tiro(Nome)).

all_ships_sunk(Ships) :-
    \+ (member(navio(_, Vivas, _), Ships), Vivas \= []).