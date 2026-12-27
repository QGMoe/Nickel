infixr:55 "丨" => OrOp.or
notation "<" X:51 ">" => X

/-- 兜底定义 -/
def CatchAll {Neume : Type} [OrOp Neume] (X : Neume) : Prop := ∀ Y : Neume , X 丨 Y = X

public class Neumatic (Neume : Type) extends Mul Neume, OrOp Neume where
  /-- 忽略算子 -/
  skip : Neume
  /-- 屏蔽算子 -/
  mask : Neume
  /-- 收尾节点 -/
  closing : Neume
  /-- 截止节点 -/
  cutoff : Neume
  /-- 经过节点 -/
  PassingNode : Neume -> Prop

  -- 连接操作
  /-- 连接结合律 -/
  concatenation_associativity: ∀ X Y Z : Neume, <X * Y> * Z = X * <Y * Z>
  /-- 忽略律 -/
  skip_law: ∀ X : Neume, X * skip = X
  /-- 收尾律 -/
  closing_law: ∀ X : Neume, closing * X = closing
  /-- 截止律 -/
  cutoff_law: ∀ X : Neume, cutoff * X = cutoff
  -- 或操作
  /-- 或结合律 -/
  or_associativity: ∀ X Y Z : Neume, <X 丨 Y> 丨 Z = X 丨 <Y 丨 Z>
  /-- 略过律 -/
  bypass_law: ∀ X : Neume, mask 丨 X = X
  /-- 兜底律 -/
  catch_all_law: CatchAll closing
  -- 相互操作
  /-- 分配律 -/
  neume_distributivity: ∀ X Y Z : Neume, (¬ CatchAll X ∨ CatchAll Z) ->  <X 丨 Y> * Z = X * Z 丨 Y * Z
  /-- 跳过律 -/
  skippable_law: ∀ X Y : Neume, <X 丨 skip> * Y = X * Y 丨 Y
  /-- 令谱遮蔽律 -/
  neume_shadowing: ∀ X Y Z : Neume, X 丨 Y 丨 X * Z = X 丨 Y
  /-- 经过节点遮蔽律 -/
  passing_node_shadowing: ∀ a X Y Z : Neume, (PassingNode a) -> a * X 丨 Y 丨 a * Z = a * X 丨 Y

notation "<>" => Neumatic.skip
notation "#" => Neumatic.mask
notation "$" => Neumatic.closing
notation "!" => Neumatic.cutoff
notation "[" X "]" "?" => X 丨 <>
notation (priority := high) "[" X "]" => X 丨 $ --会和列表冲突