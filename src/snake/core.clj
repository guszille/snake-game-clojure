(ns snake.core
  (:require [quil.core :as q]
            [quil.middleware :as m]))

;; ---------------------------------------------------------------------------
;; Constants
;; ---------------------------------------------------------------------------

(def grid-cols 30)
(def grid-rows 30)
(def cell-size 20)                    ; pixels per cell
(def width (* grid-cols cell-size))   ; window width
(def height (* grid-rows cell-size))  ; window height
(def fps 10)                          ; snake speed (frames/ticks per second)

;; ---------------------------------------------------------------------------
;; Game logic (pure functions over an immutable state map)
;; ---------------------------------------------------------------------------

(defn spawn-food
  "Pick a random cell that the snake does not currently occupy."
  [snake]
  (let [occupied (set snake)]
    (loop []
      (let [cell [(rand-int grid-cols) (rand-int grid-rows)]]
        (if (occupied cell)
          (recur)
          cell)))))

(defn initial-state
  "A fresh game: a short snake in the middle moving right, with food."
  []
  (let [snake [[15 15] [14 15] [13 15]]]  ; head first
    {:snake      snake
     :dir        [1 0]
     :next-dir   [1 0]
     :food       (spawn-food snake)
     :score      0
     :game-over? false}))

(defn out-of-bounds? [[x y]]
  (or (< x 0) (>= x grid-cols)
      (< y 0) (>= y grid-rows)))

(defn update-state
  "Advance the game by one tick."
  [{:keys [snake dir next-dir food score game-over?] :as state}]
  (if game-over?
    state
    (let [dir      next-dir                ; apply the queued turn this tick
          [hx hy]  (first snake)
          [dx dy]  dir
          new-head [(+ hx dx) (+ hy dy)]
          body     (set (butlast snake))]  ; tail moves out of the way
      (cond
        ;; wall or self collision -> game over
        (or (out-of-bounds? new-head) (body new-head))
        (assoc state :dir dir :game-over? true)

        ;; eat food -> grow (keep the whole old snake), respawn food, +1 score
        (= new-head food)
        (let [grown (vec (cons new-head snake))]
          (assoc state
                 :dir   dir
                 :snake grown
                 :food  (spawn-food grown)
                 :score (inc score)))

        ;; normal move -> advance head, drop tail
        :else
        (assoc state
               :dir   dir
               :snake (vec (cons new-head (butlast snake))))))))

;; ---------------------------------------------------------------------------
;; Input
;; ---------------------------------------------------------------------------

(def key->dir
  {:up    [0 -1]  :w [0 -1]
   :down  [0  1]  :s [0  1]
   :left  [-1 0]  :a [-1 0]
   :right [1  0]  :d [1  0]})

(defn opposite? [[ax ay] [bx by]]
  (and (= ax (- bx)) (= ay (- by))))

(defn key-pressed
  "Arrow keys / WASD steer (no instant 180° reversal). R restarts."
  [state event]
  (let [k (:key event)]
    (cond
      (= k :r) (initial-state)
      :else
      (if-let [new-dir (key->dir k)]
        ;; queue the turn; reject reversing directly onto the current heading
        (if (opposite? new-dir (:dir state))
          state
          (assoc state :next-dir new-dir))
        state))))

;; ---------------------------------------------------------------------------
;; Rendering
;; ---------------------------------------------------------------------------

(defn draw-cell [[x y]]
  (q/rect (* x cell-size) (* y cell-size) cell-size cell-size))

(defn draw-state [{:keys [snake food score game-over?]}]
  (q/background 20 20 30)

  ;; food
  (q/fill 230 70 70)
  (draw-cell food)

  ;; snake -> brighter head, greener body
  (q/no-stroke)
  (doseq [[i cell] (map-indexed vector snake)]
    (if (zero? i)
      (q/fill 120 230 120)
      (q/fill 70 180 90))
    (draw-cell cell))

  ;; score
  (q/fill 240)
  (q/text-size 18)
  (q/text (str "Score: " score) 10 24)

  ;; game over overlay
  (when game-over?
    (q/fill 0 0 0 160)
    (q/rect 0 0 width height)
    (q/fill 255)
    (q/text-align :center :center)
    (q/text-size 40)
    (q/text "GAME OVER" (/ width 2) (- (/ height 2) 20))
    (q/text-size 20)
    (q/text "Press R to restart" (/ width 2) (+ (/ height 2) 25))
    (q/text-align :left :baseline)))  ; reset alignment for next frame

(defn setup []
  (q/frame-rate fps)
  (q/text-font (q/create-font "SansSerif" 18 true))
  (initial-state))

(defn -main [& _args]
  (q/sketch
   :title       "Snake"
   :size        [width height]
   :setup       setup
   :update      update-state
   :draw        draw-state
   :key-pressed key-pressed
   :features    [:exit-on-close]
   :middleware  [m/fun-mode]))
