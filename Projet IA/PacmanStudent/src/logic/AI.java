package logic;

import java.awt.desktop.SystemEventListener;
import java.util.*;
import java.io.File;


import view.Gomme;

import static logic.Plans.AI.getVisitedStates;
import static logic.Plans.AI.visitedStates;


/**
 * class used to represent plan. It will provide for a given set of results an action to perform in each result
 */
class Plans{ // un etage de l'arbre de recherche = une profondeur de l'arbre de recherche
	// chaque action mene a un resulte et chauque resulte a plusieurs belief state
	ArrayList<Result> results; // for each result, a list of belief-states
	ArrayList<ArrayList<String>> actions; // for each result, a list of actions to perform
	
	/**
	 * construct an empty plan
	 */
	public Plans() {
		this.results = new ArrayList<Result>();
		this.actions = new ArrayList<ArrayList<String>>();
	}
	
	/**
	 * add a new pair of belief-state and corresponding (equivalent) actions 
	 * @param beliefBeliefState the belief state to add
	 * @param action a list of alternative actions to perform. Only one of them is chosen but their results should be similar
	 */
	public void addPlan(Result beliefBeliefState, ArrayList<String> action) {
		this.results.add(beliefBeliefState);
		this.actions.add(action);
	}
	
	/**
	 * return the number of belief-states/actions pairs
	 * @return the number of belief-states/actions pairs
	 */
	public int size() {
		return this.results.size();
	}
	
	/**
	 * return one of the belief-state of the plan
	 * @param index index of the belief-state
	 * @return the belief-state corresponding to the index
	 */
	public Result getResult(int index) {
		return this.results.get(index);
	}

	/**
	 * return the list of actions performed for a given belief-state
	 * @param index index of the belief-state
	 * @return the set of actions to perform for the belief-state corresponding to the index
	 */
	public ArrayList<String> getAction(int index){
		return this.actions.get(index);
	}
	public static boolean isGoal(BeliefState state) { // check if the goal is reached
		return state.getNbrOfGommes() == 0 && state.getNbrOfSuperGommes() == 0; // return true if the goal is reached
	}
	
	public void prepend(ArrayList<String> actions) {}

	// Cette fonction permet de chaîner une séquence de plans
	// en une seule structure de plan conditionnel
	public static Plans makeSequence(ArrayList<Plans> plans) {
		return new AI.SequencePlans(plans);
	}


// ajout de la fonction orSearch et andSearch (modifié avec la fonction visitedStates)
	public static Plans orSearch(BeliefState state, ArrayList<BeliefState> path) {

		if (visitedStates(state))
			return null;

		if (isGoal(state))
			return new Plans();

		Plans plans = state.extendsBeliefState();

		for (int i = 0; i < plans.size(); i++) {

			Result result = plans.getResult(i);
			ArrayList<String> actions = plans.getAction(i);

			ArrayList<BeliefState> newPath = new ArrayList<>(path);
			newPath.add(state);

			Plans plan = andSearch(result, newPath);

			if (plan != null) {
				plan.prepend(actions);
				return plan;
			}
		}

		return null;
	}

	public static Plans andSearch(Result states, ArrayList<BeliefState> path) {

		ArrayList<Plans> plans = new ArrayList<>();

		for (BeliefState child : states.getBeliefStates()) {

			if (visitedStates(child))
				continue;

			Plans plan = orSearch(child, path);

			if (plan == null)
				return null;

			plans.add(plan);
		}

		return makeSequence(plans);
	}

	public static boolean visitedStates(BeliefState state) {

		if (getVisitedStates().contains(state))
			return true;

		getVisitedStates().add(state);

		return false;
	}

// ajout de la fonction orSearch et andSearch (modifié avec la fonction visitedStates)


/*
	public Plans orSearch(BeliefState state, ArrayList<BeliefState> path) {

		if(isGoal(state))  // if the goal is reached
			return new Plans();  // return an empty plan if the goal is reached

		if(path.contains(state)) { // if the state is already visited
			// affiche le patgh et le state pour vérifier si la condition est vérifiée
			System.out.println("Le state est dans le path " + path + " state " + state);
			return null;
		}
		System.out.println("Le state n'est pas dans le path " + path + " state " + state);

		Plans plans = state.extendsBeliefState(); // get the plans, the actions and the results
		// plan is a list of actions and results for each action

		for(int i = 0; i < plans.results.size(); i++) { // for each plan
			// display the plan

			System.out.println("Plan " + i);
			System.out.println("taille du Plan " + plans.results.size());

			for(int j = 0 ; j <plans.actions.get(i).size() ; j++){
				System.out.println(plans.getAction(j));
			}

			Result result = plans.getResult(i); // get the result

			ArrayList<String> actions = plans.getAction(i); // get the actions

			String action = actions.get(i); // get the first action

			//make a copy of the path
			ArrayList<BeliefState> newPath = new ArrayList<>(path); // make a copy of the path
			newPath.add(state); // add the state to the path
			// print le newpath
			System.out.println("newPath " + newPath);

			Plans plan = andSearch(result, newPath); // search for a plan

			if(plan != null) {
				plan.prepend(actions); // prepend the actions to the plan
				return plan;
			}
		}

		return null;
	}

	public Plans andSearch(Result states, ArrayList<BeliefState> path) {

		ArrayList<Plans> plans = new ArrayList<>();


		for(BeliefState state : states.getBeliefStates()) {

			Plans plan = orSearch(state, path);

			if(plan == null)

				return null;

			plans.add(plan);
		}

		return makeSequence(plans);
	}
*/


/**
 * class used to represent a transition function i.e., a set of possible belief states the agent may be in after performing an action
 */
class Result{
	private ArrayList<BeliefState> beliefStates;

	/**
	 * construct a new result
	 * @param states the set of states corresponding to the new belief state
	 */
	public Result(ArrayList<BeliefState> states) {
		this.beliefStates = states;
	}

	/**
	 * returns the number of belief states
	 * @return the number of belief states
	 */
	public int size() {
		return this.beliefStates.size();
	}

	/**
	 * return one of the belief state
	 * @param index the index of the belief state to return
	 * @return the belief state to return
	 */
	public BeliefState getBeliefState(int index) {
		return this.beliefStates.get(index);
	}
	
	/**
	 * return the list of belief-states
	 * @return the list of belief-states
	 */
	public ArrayList<BeliefState> getBeliefStates(){
		return this.beliefStates;
	}
}


/**
 * class implement the AI to choose the next move of the Pacman
 */
public class AI{

	/**
	 * function that compute the next action to do (among UP, DOWN, LEFT, RIGHT)
	 * @param beliefState the current belief-state of the agent
	 * @param deepth the deepth of the search (size of the largest sequence of action checked)
	 * @return a string describing the next action (among PacManLauncher.UP/DOWN/LEFT/RIGHT)
	 */
	private static final Set<BeliefState> visitedStates = new HashSet<>();			// ajout
	//public static String findNextMove(BeliefState beliefState) {

	//	return PacManLauncher.LEFT;
	//}

	public static Set<BeliefState> getVisitedStates() { 			// ajout
		return visitedStates;
	}

	public static boolean visitedStates(BeliefState state) {					// ajout

		if (visitedStates.contains(state)) {
			return true;
		}

		visitedStates.add(state);
		return false;
	}


	public static String findNextMove(BeliefState beliefState) throws Exception {
		// Define the goal condition
		Plans goal = new Plans();

	//	goal.addPlan(new Result(new ArrayList<BeliefState>() {{
	//		add(emptyState);
//		}}), new ArrayList<>());

		// Perform an OR-SEARCH to find a plan to achieve the goal
		Plans planToGoal = new Plans().orSearch(beliefState, new ArrayList<>());

		// Check if a plan was found
		if (planToGoal != null && planToGoal.size() > 0) {
			// Extract the first action from the plan
			return planToGoal.getAction(0).get(0);
		}

		// If no plan was found, return a default action (e.g., move left)
		return PacManLauncher.LEFT;
	}


	/*
	public static String goToObjectif(BeliefState beliefState, char objectif) throws Exception {

		// Chemin de la carte
		String mapPath = "/Users/raphael/Desktop/IA/Projet IA/PacmanStudent/doc/map1.map";

		// Ouvrir et lire la carte
		File file = new File(mapPath);
		Scanner scanner = new Scanner(file);

		// Stocker dans matrice
		char[][] map = new char[31][28];
		for(int i=0; i<31; i++) {
			String line = scanner.nextLine();
			for(int j=0; j<line.length(); j++) {
				map[i][j] = line.charAt(j);
			}
		}

		// Fermer fichier
		scanner.close();

		// Position pacman
		int xPacMan = beliefState.getPacmanPos().x;
		int yPacMan = beliefState.getPacmanPos().y;

		int distMin = Integer.MAX_VALUE;
		String meilleureAction = null;

		// Parcourir la carte lue
		for(int i=0; i<map.length; i++) {
			for(int j=0; j<map[0].length; j++) {

				if(map[i][j] == objectif) {

					// Calculer distance
					int dist = Math.abs(xPacMan-i) + Math.abs(yPacMan-j);

					if(dist < distMin) {
						distMin = dist;

						// Définir meilleure action
						if(i < xPacMan) meilleureAction = PacManLauncher.UP;
						else if(i > xPacMan) meilleureAction = PacManLauncher.DOWN;
						else if(j < yPacMan) meilleureAction = PacManLauncher.LEFT;
						else if(j > yPacMan) meilleureAction = PacManLauncher.RIGHT;
					}
				}
			}
		}

		return meilleureAction;
	} */



	public class SequencePlans extends Plans {

		ArrayList<Plans> sequence;

		public SequencePlans(ArrayList<Plans> plans) {
			this.sequence = plans;
		}
		public void prepend(ArrayList<String> actions) {
			for(Plans plan : this.sequence) {
				plan.prepend(actions);
			}
		}

	}




	public static double betterHeuristic(BeliefState state) {    // heuristique sans la distance de manathan

		double score = state.getScore();

		// Ajouter un bonus si Pacman est proche d'une super gomme
		int distToSuperGum = computeDistToClosestSuperGum(state);
		if (distToSuperGum <= 2) {
			score += 50;
		}

		// Ajouter un malus si Pacman est proche d'un fantôme
		int distToClosestGhost = computeDistToClosestGhost(state);
		if (distToClosestGhost <= 2) {
			score -= 100;
		}

		return score;
	}

	private static int computeDistToClosestSuperGum(BeliefState state) {
		int minDist = Integer.MAX_VALUE;

		// Parcourir la carte
		for(int i=0; i<state.getMap().length; i++) {
			for(int j=0; j<state.getMap()[0].length; j++) {
				if(state.getMap(i,j) == '*') { // Super gomme
					int dist = Math.abs(state.getPacmanPosition().x - i) + Math.abs(state.getPacmanPosition().y - j);
					minDist = Math.min(dist, minDist);
				}
			}
		}

		return minDist;
	}

	private static int computeDistToClosestGhost(BeliefState state) {
		int minDist = Integer.MAX_VALUE;

		// Parcourir les positions des fantômes
		for(int i=0; i < state.getNbrOfGhost(); i++) {
			Position ghostPos = state.getGhostPositions(i).first();
			int dist = Math.abs(state.getPacmanPosition().x - ghostPos.x) + Math.abs(state.getPacmanPosition().y - ghostPos.y);
			minDist = Math.min(dist, minDist);
		}

		return minDist;
	}






}}



